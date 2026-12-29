"""One bounded RGB challenger. No downloaded weights or test-set tuning."""

import argparse
import time
import zipfile
import numpy as np
import torch
from torch import nn
from prepare import LABELS, sha
from rgb_data import OUT
from train import metrics, write

DIGEST = "74643311faa2d67b0c3996977cccc77b6455b2d93d8db43b7a49a777d25274de"
SEED = 20261229


def dataset():
    path = OUT / "rgb.npz"
    with zipfile.ZipFile(path) as f:
        if len(f.infolist()) != 5 or sum(e.file_size for e in f.infolist()) > 30000000:
            raise ValueError("Invalid size")
    with np.load(path, allow_pickle=False) as f:
        if str(f["digest"]) != DIGEST or f["x"].shape != (4897, 32, 32, 3):
            raise ValueError("Unexpected split")
        x = torch.from_numpy(f["x"]).permute(0, 3, 1, 2).float() / 127.5 - 1
        y = torch.from_numpy(f["y"]).long()
        return {
            s: (x[f["split"] == s], y[f["split"] == s], f["ids"][f["split"] == s])
            for s in ("train", "val", "test")
        }


def model():
    blocks = []
    for a, b in [(3, 24), (24, 40), (40, 64)]:
        blocks += [
            nn.Conv2d(a, b, 3, bias=False),
            nn.BatchNorm2d(b),
            nn.ReLU(),
            nn.MaxPool2d(2),
        ]
    return nn.Sequential(*blocks, nn.Flatten(), nn.Dropout(0.25), nn.Linear(256, 8))


def fit(data, path, smoke, resume):
    torch.manual_seed(SEED)
    train, y, _ = data["train"]
    val, vy, _ = data["val"]
    net = model()
    crit = nn.CrossEntropyLoss(
        weight=torch.bincount(y).float().rsqrt(), label_smoothing=0.015
    )
    opt = torch.optim.AdamW(net.parameters(), lr=0.002, weight_decay=0.005)
    best, stale, curve = 1e6, 0, []
    checkpoint = path / "latest.pt"
    if resume:
        with zipfile.ZipFile(checkpoint) as z:
            if len(z.infolist()) > 140 or sum(i.file_size for i in z.infolist()) > 6000000:
                raise ValueError("Invalid checkpoint")
        state = torch.load(checkpoint, weights_only=True, map_location="cpu")
        if state["data"] != DIGEST:
            raise ValueError("Split changed")
        net.load_state_dict(state["net"])
        opt.load_state_dict(state["opt"])
        best, stale, curve, winner = (
            state["best"],
            state["stale"],
            state["curve"],
            state["winner"],
        )
        torch.set_rng_state(state["rng"])
    for epoch in range(len(curve), 3 if smoke else 65):
        if stale >= 12:
            break
        net.train()
        cost = 0
        for g in opt.param_groups:
            g["lr"] = 0.002 * (0.4 if epoch >= 24 else 1) * (0.4 if epoch >= 42 else 1)
        for ix in torch.randperm(len(train)).split(96):
            batch = train[ix]
            n = len(batch)
            # Augment only after split. Never wrap an edge into the opposite side.
            batch = torch.rot90(batch, int(torch.randint(4, ())), [2, 3])
            if torch.rand(()) < 0.5:
                batch = batch.flip(3)
            u, v = torch.randint(5, (2,)).tolist()
            batch = nn.functional.pad(batch, (2, 2, 2, 2), mode="replicate")[
                :, :, u : u + 32, v : v + 32
            ]
            jitter = (
                batch * (0.8 + 0.4 * torch.rand(n, 1, 1, 1))
                + torch.rand(n, 1, 1, 1) * 0.24
                - 0.12
            )
            loss = crit(net(jitter.clamp(-1, 1)), y[ix])
            opt.zero_grad(set_to_none=True)
            loss.backward()
            opt.step()
            cost += float(loss.detach()) * n
        net.eval()
        with torch.no_grad():
            scores = net(val)
            score = float(crit(scores, vy))
            curve.append(
                [
                    epoch + 1,
                    cost / len(train),
                    score,
                    float((scores.argmax(1) == vy).float().mean()),
                ]
            )
        if score < best - 0.0002:
            best, stale = score, 0
            winner = {k: t.clone() for k, t in net.state_dict().items()}
        else:
            stale += 1
        tmp = path / "writing.pt"
        torch.save(
            dict(
                data=DIGEST,
                net=net.state_dict(),
                opt=opt.state_dict(),
                best=best,
                stale=stale,
                curve=curve,
                winner=winner,
                rng=torch.get_rng_state(),
            ),
            tmp,
        )
        tmp.replace(checkpoint)
        print(curve[-1], flush=True)
    net.load_state_dict(winner)
    return net.eval(), curve


def export(net, fmt):
    layers = []
    for i in (0, 4, 8, 14):
        layer = net[i] if i == 14 else nn.utils.fusion.fuse_conv_bn_eval(net[i], net[i + 1])
        w, b = [p.detach().clone() for p in (layer.weight, layer.bias)]
        scale = 1.0
        if fmt == "int8":
            scale = float(w.abs().max()) / 127
            w = (w / scale).round().clamp(-127, 127).to(torch.int8)
        if fmt == "float16":
            w, b = w.half(), b.half()
        layers.append(dict(weights=w.flatten().tolist(), scale=scale, bias=b.tolist()))
    return layers


def forward(x, layers):
    for i, layer in enumerate(layers):
        w = torch.tensor(layer["weights"], dtype=torch.float32) * layer["scale"]
        b = torch.tensor(layer["bias"])
        if i == 3:
            return nn.functional.linear(x.flatten(1), w.reshape(8, 256), b)
        x = nn.functional.max_pool2d(
            torch.relu(nn.functional.conv2d(x, w.reshape(-1, x.shape[1], 3, 3), b)), 2
        )


def evaluate(net, data, path, curve, elapsed):
    formats = {f: export(net, f) for f in ("float32", "float16", "int8")}
    x, y, ids = data["val"]
    scores = forward(x, formats["int8"])
    torch.testing.assert_close(net(x), forward(x, formats["float32"]), atol=1e-4, rtol=1e-4)
    temp = min(
        (0.75, 1.0, 1.25, 1.5, 1.75, 2.0),
        key=lambda t: float(nn.functional.cross_entropy(scores / t, y)),
    )
    probs = (scores / temp).softmax(1)
    sweep = {}
    for i in range(50, 100):
        t = i / 100
        m = metrics(probs, y, ids, t)
        sweep[t] = {
            k: m[k]
            for k in (
                "precision",
                "recall",
                "f1",
                "unknownHits",
                "unknownCount",
                "accepted",
            )
        }
    ok = [
        t
        for t, m in sweep.items()
        if m["precision"] >= 0.9 and m["unknownHits"] <= 0.02 * m["unknownCount"]
    ]
    # Fail closed if no eligible cutoff. Only the historical development benchmark follows.
    threshold = max(ok, key=lambda t: (sweep[t]["f1"], t)) if ok else 0.99
    weights = formats["int8"]
    weights[-1]["scale"] /= temp
    weights[-1]["bias"] = [v / temp for v in weights[-1]["bias"]]
    write(
        path / "color.json",
        dict(version="rgb-1", labels=LABELS, threshold=threshold, layers=weights),
    )
    write(
        path / "validation.json",
        dict(
            curve=curve,
            threshold=threshold,
            temperature=temp,
            sweep=sweep,
            eligible=bool(ok),
        ),
    )
    x, y, ids = data["test"]
    results = {}
    for fmt, packed in formats.items():
        scores = forward(x, packed)
        pred = (scores / (1 if fmt == "int8" else temp)).softmax(1)
        results[fmt] = metrics(pred, y, ids, threshold)
    raw = (path / "color.json").read_bytes()
    write(
        path / "evaluation.json",
        dict(
            seed=SEED,
            split=DIGEST,
            seconds=elapsed,
            sha256=sha(raw),
            size=len(raw),
            test=results,
        ),
    )
    print(
        "Selected",
        temp,
        threshold,
        "test",
        {k: v for k, v in results["int8"].items() if isinstance(v, (float, int))},
    )


if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("--smoke", action="store_true")
    p.add_argument("--resume", action="store_true")
    args = p.parse_args()
    path = OUT / ("smoke" if args.smoke else "run")
    path.mkdir(exist_ok=True)
    data = dataset()
    start = time.perf_counter()
    trained, history = fit(data, path, args.smoke, args.resume)
    if not args.smoke:
        with torch.no_grad():
            evaluate(trained, data, path, history, time.perf_counter() - start)
