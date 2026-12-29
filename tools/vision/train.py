"""Fit a tightly framed component classifier, then evaluate a frozen export once."""

from __future__ import annotations

import argparse
import json
import time
import zipfile

import numpy as np
import torch
from torch import nn

from prepare import LABELS, SEED, SHA, WORK, sha
from portable import REGISTRY, infer, verify

torch.set_num_threads(2)
torch.use_deterministic_algorithms(True)


def data(root):
    with zipfile.ZipFile(root / "data.npz") as z:
        if len(z.infolist()) != 6 or sum(t.file_size for t in z.infolist()) > 100_000_000:
            raise ValueError("Unexpected training arrays")
    with np.load(root / "data.npz", allow_pickle=False) as f:
        x, y, split, group, ids = (f[k] for k in ("X", "y", "split", "group", "ids"))
        if x.shape != (len(y), 24, 24) or x.dtype != np.uint8 or y.min() < 0 or y.max() > 7:
            raise ValueError("Input contract")
        source = {}
        for g, s in zip(group, split, strict=True):
            if source.setdefault(g, s) != s:
                raise ValueError("Scene leakage")
        if len(set(ids)) != len(y):
            raise ValueError("Duplicate IDs")
        return {
            s: (
                torch.from_numpy(x[split == s]).float().reshape(-1, 576) / 127.5 - 1,
                torch.from_numpy(y[split == s]).long(),
                ids[split == s],
            )
            for s in ("train", "val", "test")
        }, str(f["version"])


def train(d, version, out, epochs, resume):
    torch.manual_seed(SEED)
    x, y, _ = d["train"]
    vx, vy, _ = d["val"]
    model = nn.Sequential(
        nn.Unflatten(1, (1, 24, 24)),
        nn.Conv2d(1, 12, 3),
        nn.ReLU(),
        nn.MaxPool2d(2),
        nn.Conv2d(12, 24, 3),
        nn.ReLU(),
        nn.MaxPool2d(2),
        nn.Conv2d(24, 48, 3),
        nn.ReLU(),
        nn.Flatten(),
        nn.Dropout(0.18),
        nn.Linear(192, 8),
    )
    opt = torch.optim.AdamW(model.parameters(), lr=0.002, weight_decay=0.01)
    best, start, stale, history = float("inf"), 0, 0, []
    checkpoint = out / "state.npz"
    if resume:
        with zipfile.ZipFile(checkpoint) as z:
            if len(z.infolist()) > 64 or sum(t.file_size for t in z.infolist()) > 5_000_000:
                raise ValueError("Checkpoint size")
        with np.load(checkpoint, allow_pickle=False) as state:
            if str(state["version"]) != version:
                raise ValueError("Dataset changed")
            start, best, stale = (
                int(state["epoch"]),
                float(state["best"]),
                int(state["stale"]),
            )
            history = state["history"].tolist()
            torch.set_rng_state(torch.from_numpy(state["rng"]))
            winner = {}
            for i, (key, p) in enumerate(model.named_parameters()):
                p.data.copy_(torch.from_numpy(state[key]))
                winner[key] = state["best" + key]
                for k in ("step", "exp_avg", "exp_avg_sq"):
                    opt.state[p][k] = torch.from_numpy(state[f"{i}.{k}"])
    weights = 1 / torch.bincount(y).float().sqrt()
    validation = nn.CrossEntropyLoss(weight=weights)
    crit = nn.CrossEntropyLoss(weight=weights, label_smoothing=0.02)
    for epoch in range(start, epochs):
        if stale >= 14:
            break
        model.train()
        total = 0.0
        for idx in torch.randperm(len(x)).split(96):
            # Only training data is augmented. Small framing and lighting variations.
            batch = x[idx].reshape(-1, 1, 24, 24)
            a = torch.rand(len(idx), 1, 1, 1)
            jitter = (0.85 + 0.3 * a) * batch + (torch.rand_like(a) - 0.5) * 0.17
            inputs = torch.roll(
                jitter, tuple(torch.randint(-1, 2, (2,)).tolist()), dims=(2, 3)
            ).clamp(-1, 1)
            opt.zero_grad(set_to_none=True)
            loss = crit(model(inputs.flatten(1)), y[idx])
            loss.backward()
            opt.step()
            total += loss.item() * len(idx)
        model.eval()
        with torch.no_grad():
            logits = model(vx)
            val = validation(logits, vy).item()
            acc = (logits.argmax(1) == vy).float().mean().item()
        history.append([epoch + 1, total / len(x), val, acc])
        if val < best - 0.0002:
            best, stale = val, 0
            winner = {k: v.detach().numpy().copy() for k, v in model.named_parameters()}
        else:
            stale += 1
        state = {k: v.detach().numpy() for k, v in model.named_parameters()}
        state.update({"best" + k: v for k, v in winner.items()})
        for i, p in enumerate(model.parameters()):
            state.update({f"{i}.{k}": v.numpy() for k, v in opt.state[p].items()})
        np.savez(
            out / "writing.npz",
            **state,
            rng=torch.get_rng_state().numpy(),
            epoch=epoch + 1,
            version=version,
            best=best,
            stale=stale,
            history=history,
        )
        (out / "writing.npz").replace(checkpoint)
        if (epoch + 1) % 10 == 0:
            print(history[-1])
    print(
        "Epoch, train loss, validation loss, validation top-1",
        history[0],
        min(history, key=lambda h: h[2]),
    )
    return winner, history


def layers(w, fmt):
    packed = []
    for i in ("1", "4", "7", "11"):
        weights = w[i + ".weight"]
        bias = w[i + ".bias"]
        scale = 1.0
        if fmt == "int8":
            scale = float(abs(weights).max() / 127)
            weights = np.rint(weights / scale).clip(-127, 127).astype(np.int8)
        if fmt == "float16":
            weights = weights.astype(np.float16)
            bias = bias.astype(np.float16)
        packed.append(
            dict(weights=weights.flatten().tolist(), bias=bias.tolist(), scale=scale)
        )
    return packed


def logits(x, packed):
    x = x.reshape(-1, 1, 24, 24)
    for i, layer in enumerate(packed):
        weights = torch.tensor(layer["weights"], dtype=torch.float32) * layer["scale"]
        bias = torch.tensor(layer["bias"])
        if i == 3:
            x = nn.functional.linear(x.flatten(1), weights.reshape(8, 192), bias)
        else:
            x = torch.relu(
                nn.functional.conv2d(x, weights.reshape(-1, x.shape[1], 3, 3), bias)
            )
            if i < 2:
                x = nn.functional.max_pool2d(x, 2)
    return x


def metrics(pred, y, ids, t):
    p = pred.numpy()
    y = y.numpy()
    conf = p.max(1)
    guess = p.argmax(1)
    chosen = np.where(conf >= t, guess, 7)
    supported = y < 7
    accepted = chosen < 7
    tp = int(np.sum((chosen == y) & accepted))
    fp = int(accepted.sum()) - tp
    fn = int(supported.sum()) - tp
    matrix = np.zeros((8, 8), dtype=int)
    np.add.at(matrix, (y, chosen), 1)

    def stats(ok, wrong, missed):
        return dict(
            precision=ok / max(1, ok + wrong),
            recall=ok / max(1, ok + missed),
            f1=2 * ok / max(1, 2 * ok + wrong + missed),
        )

    def examples(mask):
        return [
            dict(
                sample=str(ids[i]),
                expected=LABELS[y[i]],
                guess=LABELS[guess[i]],
                score=float(conf[i]),
                outcome=LABELS[chosen[i]],
            )
            for i in np.flatnonzero(mask)[:4]
        ]

    per = {}
    for i, k in enumerate(LABELS[:-1]):
        ok = int(matrix[i, i])
        per[k] = dict(
            support=int(matrix[i].sum()),
            **stats(ok, int(matrix[:, i].sum()) - ok, int(matrix[i].sum()) - ok),
        )
    calibration = 0.0
    for i in range(10):
        mask = np.minimum(9, (conf * 10).astype(int)) == i
        if mask.any():
            calibration += float(
                mask.mean() * abs(conf[mask].mean() - (guess[mask] == y[mask]).mean())
            )
    return dict(
        **stats(tp, fp, fn),
        tp=tp,
        fp=fp,
        fn=fn,
        n=len(y),
        top1=float((guess[supported] == y[supported]).mean()),
        ece10=calibration,
        accepted=int(accepted.sum()),
        unknownHits=int((~supported & accepted).sum()),
        unknownCount=int((~supported).sum()),
        perClass=per,
        confusion=matrix.tolist(),
        falsePositive=examples(accepted & (chosen != y)),
        falseNegative=examples(supported & (chosen != y)),
    )


def write(path, doc):
    path.write_bytes(
        json.dumps(doc, ensure_ascii=True, allow_nan=False, separators=(",", ":")).encode()
    )


def export(d, w, version, history, folder):
    vx, vy, vid = d["val"]
    tx, ty, tid = d["test"]
    packed = layers(w, "int8")
    vs = logits(vx, packed)
    # Choose temperature and abstention policy on validation only. Test data stays untouched.
    temperature = min(
        (0.75, 1.0, 1.25, 1.5, 2.0, 2.5, 3.0),
        key=lambda temp: float(nn.functional.cross_entropy(vs / temp, vy)),
    )
    probs = torch.softmax(vs / temperature, dim=1)
    sweep = {
        str(t): metrics(probs, vy, vid, t)
        for t in (0.5, 0.6, 0.7, 0.8, 0.85, 0.9, 0.95, 0.975, 0.99)
    }
    eligible = [
        (v["f1"], float(k))
        for k, v in sweep.items()
        if v["precision"] >= 0.9
        and v["unknownHits"] <= 0.05 * v["unknownCount"]
        and v["accepted"] >= 20
    ]
    threshold = max(eligible)[1] if eligible else 0.99
    print("Validation policy", temperature, threshold, "feasible", bool(eligible))
    packed[-1]["scale"] /= temperature
    packed[-1]["bias"] = [v / temperature for v in packed[-1]["bias"]]
    doc = dict(
        version="k02.2",
        labels=LABELS,
        size=24,
        hidden=192,
        threshold=threshold,
        layers=packed,
        experimental=True,
    )
    folder.mkdir(exist_ok=True, parents=True)
    write(folder / "lens.json", doc)
    parity = [(i * 17 + i // 24 * 9) % 256 for i in range(576)]
    write(folder / "parity.json", dict(pixels=parity, scores=infer(doc, parity)))
    outcome = {}
    for fmt in ("float32", "float16", "int8"):
        scores = (
            logits(tx, packed)
            if fmt == "int8"
            else logits(tx, layers(w, fmt)) / temperature
        )
        m = metrics(torch.softmax(scores, dim=1), ty, tid, threshold)
        outcome[fmt] = m
        print(fmt, {k: round(v, 4) for k, v in m.items() if isinstance(v, (int, float))})
    latency = []
    for _ in range(25):
        t = time.perf_counter()
        infer(doc, parity)
        latency.append((time.perf_counter() - t) * 1000)
    m = outcome["int8"]
    reg = dict(
        status="experimental",
        version=doc["version"],
        labels=LABELS,
        threshold=threshold,
        validationPolicyMet=bool(eligible),
        architecture="24x24 Y, valid 3x3 ReLU 12/pool 24/pool 48, 192 x 8 softmax",
        input="Upright center square Y, nearest pixel floor((i+.5)*side/24), row major /127.5 - 1",
        output="Family scores, last label Other. Require user review.",
        targets=["Offline Java CPU experiment", "Python reference"],
        shape=[24, 24, 1],
        dataset="ElectroCom61 v2",
        datasetSha256=SHA,
        recordsSha256=version,
        source="https://doi.org/10.17632/6scy6h8sjz.2",
        credit="Md Faiyaz Abdullah Sayeedi Faiyaz, Anas Mohammad Ishfaqul Muktadir Osmani, Taimur Rahman and Jannatul Ferdous Deepti, 2024. Cropped, regrouped, trained, quantized.",
        licence="https://creativecommons.org/licenses/by/4.0/",
        limitations="Human boxes. One object. Unknown physical overlap. No model, count, safety or automatic inventory inference.",
        test={k: v for k, v in m.items() if isinstance(v, (float, int))},
        sha256=sha((folder / "lens.json").read_bytes()),
    )
    write(folder / "registry.json", reg)
    verify(folder)
    return dict(
        epochs=len(history),
        best=min(history, key=lambda h: h[2]),
        initial=history[0],
        validation=sweep[str(threshold)],
        sweep={
            k: {i: n for i, n in v.items() if isinstance(n, (float, int))}
            for k, v in sweep.items()
        },
        temperature=temperature,
        threshold=threshold,
        policyMet=bool(eligible),
        test=outcome,
        pythonMs=np.percentile(latency[5:], [50, 95]).tolist(),
    )


if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--smoke", action="store_true")
    p.add_argument("--resume", action="store_true")
    p.add_argument(
        "--register",
        action="store_true",
        help="Write reviewed public run into packages/vision",
    )
    args = p.parse_args()
    if args.smoke and args.register:
        p.error("Cannot register a smoke run")
    dataset, release = data(WORK / "public")
    out = WORK / ("cnn-smoke" if args.smoke else "cnn")
    out.mkdir(exist_ok=True, parents=True)
    weights, log = train(dataset, release, out, 3 if args.smoke else 100, args.resume)
    if not args.smoke:
        results = export(dataset, weights, release, log, REGISTRY if args.register else out)
        write(out / "metrics.json", results)
