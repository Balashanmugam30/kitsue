"use client";
import Image from "next/image";
import { useRef, useState, useEffect } from "react";
import { flushSync } from "react-dom";
import { Planner } from "./planner";
import { Icon, Brand } from "./art";
import { Portal, Navigation } from "./portal";
import catalog from "../../../packages/project-knowledge/catalog.json";
type Plan = (typeof catalog.plans)[number];
type Part = keyof typeof catalog.parts;
const [uno, esp] = catalog.plans;
const tags = [
  ["Enclosure", "The vented shell lifts away for access to the board."],
  [
    "Control board",
    "A controller reads sensor signals and directs the motors.",
  ],
  ["Drive system", "Geared wheels turn motor output into motion."],
];

const media: Record<string, string> = {
  uno: "board",
  esp: "esp",
  adder: "pulse",
  rain: "rain",
  bridge: "bridge",
  log: "code",
  iris: "grow",
  spectrum: "optic",
};
const picture = (p: Plan) => "/" + media[p.id] + ".webp";
const repo =
  "https://github.com/Balashanmugam30/kitsue/blob/k03/reliability-and-completion/";
function summary(p: Plan, owned: boolean) {
  let total = 0,
    missing = false;
  for (const [id, count] of Object.entries(p.bom)) {
    if (id === "uno" && owned) continue;
    const price = catalog.parts[id as Part].price;
    if (price === null) missing = true;
    else total += price * count;
  }
  return (
    ["", "Starter", "Builder", "Advanced", "Capstone", "Research"][p.level] +
    " · " +
    p.hours +
    " h · " +
    currency(total) +
    (missing ? " + unpriced" : "")
  );
}
const flow = [
  ["Idea", "Count button presses with a pocket counter."],
  ["Requirements", "Record each press once and display the tally over USB."],
  ["Parts", "Match the board, cable, leads and toolchain before buying."],
  ["Build", uno.path],
  [
    "Test",
    "Make ten deliberate presses. Compare the serial count with your own tally.",
  ],
];
function currency(x: number) {
  return "₹" + (x / 100).toLocaleString("en-IN");
}
export default function Home() {
  const [node, setNode] = useState(0),
    [owned, setOwned] = useState(true);
  const [search, setSearch] = useState(""),
    [kind, setKind] = useState("All");
  const [plan, setPlan] = useState<Plan | null>(null),
    [idea, setIdea] = useState(""),
    [goal, setGoal] = useState(""),
    [constraints, setConstraints] = useState(""),
    [manual, setManual] = useState(false),
    [pattern, setPattern] = useState("");
  const modal = useRef<HTMLDialogElement>(null);

  const finger = useRef(0);
  const origin = useRef<HTMLElement | null>(null);
  function dismiss() {
    if (history.state?.kitsuePreview) history.back();
    else modal.current?.close();
  }
  function show(p: Plan | null, source?: HTMLElement) {
    origin.current =
      source?.closest("button") ?? (document.activeElement as HTMLElement);
    const rect = source?.getBoundingClientRect();
    flushSync(() => {
      setPlan(p);
      setManual(false);
    });
    const dialog = modal.current!;
    dialog.showModal();
    dialog.scrollTop = 0;
    history.pushState(
      { ...history.state, kitsuePreview: true },
      "",
      location.href,
    );
    const hero = dialog.querySelector(".expanded-media");
    if (
      hero &&
      rect &&
      !matchMedia("(prefers-reduced-motion: reduce)").matches
    ) {
      const end = hero.getBoundingClientRect();
      hero.animate(
        [
          {
            transformOrigin: "0 0",
            transform:
              "translate(" +
              (rect.x - end.x) +
              "px," +
              (rect.y - end.y) +
              "px) scale(" +
              rect.width / end.width +
              "," +
              rect.height / end.height +
              ")",
          },
          { transformOrigin: "0 0", transform: "none" },
        ],
        { duration: 410, easing: "cubic-bezier(.18,.74,.2,1)" },
      );
    }
  }
  useEffect(() => {
    const back = () => {
      if (history.state?.kitsuePreview) modal.current?.showModal();
      else if (modal.current?.open) {
        modal.current.close();
        requestAnimationFrame(() =>
          origin.current?.focus({ preventScroll: true }),
        );
      }
    };
    const online = () =>
      document
        .getElementById("network")
        ?.toggleAttribute("hidden", navigator.onLine);
    online();
    window.addEventListener("offline", online);
    window.addEventListener("online", online);
    window.addEventListener("popstate", back);
    const areas = document.querySelectorAll<HTMLElement>("[data-scene]");
    const reduce = matchMedia("(prefers-reduced-motion: reduce)");
    let frame = 0;
    const draw = () => {
      frame = 0;
      for (const area of areas) {
        const r = area.getBoundingClientRect();
        if (r.top > innerHeight + 200 || r.bottom < -200) continue;
        const t = reduce.matches
          ? 1
          : Math.min(
              1,
              Math.max(0, (innerHeight - r.top) / (innerHeight * 0.78)),
            );
        area.style.setProperty("--travel", String(1 - t));
      }
    };
    const tick = () => {
      if (!frame) frame = requestAnimationFrame(draw);
    };
    draw();
    window.addEventListener("scroll", tick, { passive: true });
    window.addEventListener("resize", tick);
    reduce.addEventListener("change", tick);
    return () => {
      cancelAnimationFrame(frame);
      window.removeEventListener("scroll", tick);
      window.removeEventListener("resize", tick);
      window.removeEventListener("popstate", back);
      window.removeEventListener("online", online);
      window.removeEventListener("offline", online);
      reduce.removeEventListener("change", tick);
    };
  }, [search, kind]);
  const filtered = catalog.plans.filter(
    (p) =>
      (kind === "All" || p.mode === kind || p.kind === kind) &&
      [p.title, p.domain, p.skill, p.goal]
        .join(" ")
        .toLowerCase()
        .includes(search.toLowerCase().trim()),
  );
  return (
    <main>
      <Navigation />
      <div hidden id="network" role="status">
        Offline · Use the built-in estimate.
      </div>
      <Portal />
      <section className="wrap universe" id="ideas">
        <div className="intro">
          <h2>
            Choose a build<em>.</em>
          </h2>
          <div className="toolbar">
            <label className="search">
              <Icon name="search" />
              <input
                name="project-search"
                aria-label="Search projects"
                type="search"
                placeholder="Find a skill or project"
                value={search}
                onChange={(e) => setSearch(e.target.value)}
              />
            </label>
            <select
              name="project-type"
              aria-label="Project type"
              value={kind}
              onChange={(e) => setKind(e.target.value)}
            >
              {[
                "All",
                "Hardware",
                "Software",
                "Experiment",
                "Mini-project",
                "Capstone",
                "Research",
              ].map((k) => (
                <option key={k} value={k}>
                  {k === "All" ? "All types" : k}
                </option>
              ))}
            </select>
          </div>
        </div>
        <p>
          Estimated purchases with a computer and the listed software.{" "}
          {owned ? "Uno included in My Kit." : ""}
        </p>
        {(search || kind !== "All") && (
          <button
            className="under"
            onClick={() => {
              setSearch("");
              setKind("All");
            }}
          >
            Reset search <Icon name="close" />
          </button>
        )}
        {!filtered.length && (
          <p role="status">
            No match. Try a different skill or clear the filters.
          </p>
        )}
        <Planner owned={owned} />
        <div className="gallery">
          {filtered.map((p) => (
            <button
              key={p.id}
              data-scene
              className="sample"
              onClick={(e) => show(p, e.currentTarget.querySelector("img")!)}
            >
              <span className="plate">
                <Image src={picture(p)} alt="" width={600} height={480} />
                <b className="round glass">
                  <Icon name="arrow" />
                </b>
              </span>
              <strong>{p.title}</strong>
              <small>{summary(p, owned)}</small>
            </button>
          ))}
        </div>
        <small>
          Editorial images and diagrams illustrate the subject. Verify the
          hardware against its documentation.
        </small>
      </section>
      <section id="studio" className="studio" data-scene>
        <div className="wrap duo">
          <div>
            <h2>
              Idea Studio<em>.</em>
            </h2>
            <p>
              Start from a project or write your own brief. Choose a pattern to
              map the steps.
            </p>
            <div className="actions">
              <a className="button solid" href="#ideas">
                Find an idea
              </a>
              <button className="button" onClick={() => show(null)}>
                I have an idea
              </button>
            </div>
          </div>
          <div className="plan">
            <Image alt="" src="/sketch.webp" width={310} height={310} />
            <div className="nodes">
              {flow.map(([name], i) => (
                <button
                  aria-pressed={i === node}
                  key={name}
                  onClick={() => setNode(i)}
                >
                  {name}
                </button>
              ))}
            </div>
            <p key={node} aria-live="polite">
              {flow[node][1]}
            </p>
          </div>
        </div>
      </section>
      <Kit owned={owned} setOwned={setOwned} />
      <section className="lens" data-scene id="lens">
        <div className="wrap duo">
          <div>
            <h2>
              Through
              <br />
              the Lens<em>.</em>
            </h2>
            <p>
              Experimental Android Lens suggested the correct family for 212 of
              336 labelled crops. It also accepted 20 of 304 unknowns. Check the
              exact part yourself.
            </p>
            <small>Browser simulation · No detection or AR verification.</small>
          </div>
          <div className="phone">
            <Image
              src="/studio.webp"
              fill
              alt="Illustrated workbench inside the camera frame"
            />
            <i />
            <i />
            <i />
            <i />
            <span className="glass">
              <Icon name="camera" /> Preview only
            </span>
          </div>
        </div>
      </section>
      <Journey />
      <Demo />
      <div className="curtain">
        <section className="closeout" data-scene>
          <Image src="/gears.webp" width={360} height={360} alt="" />
          <Image src="/sketch.webp" width={360} height={360} alt="" />
          <Brand />
          <h2>
            Your ideas.
            <br />
            Made real<em>.</em>
          </h2>
          <a className="button solid" href="#ideas">
            Explore projects <Icon name="arrow" />
          </a>
        </section>
        <footer className="wrap">
          <div className="actions">
            <Brand />
            <a href="#studio">Idea Studio</a>
            <a href="#journey">How it works</a>
            <a href="#demo">Demo</a>
            <a href={repo + "docs/onboarding/ANDROID-BEGINNER-GUIDE.md"}>
              Android guide
            </a>
            <a href="/privacy">Privacy</a>
            <a href={repo + "README.md"}>Docs</a>
          </div>
          <details>
            <summary>Image credits</summary>
            <small>
              Cropped photos from Wikimedia Commons ·{" "}
              <a href="https://commons.wikimedia.org/wiki/File:Arduino_Uno_-_R3.jpg">
                Arduino Uno by SparkFun Electronics
              </a>{" "}
              (
              <a href="https://creativecommons.org/licenses/by/2.0/">
                CC BY 2.0
              </a>
              ) ·{" "}
              <a href="https://commons.wikimedia.org/wiki/File:Steel_truss_arch_8095.jpg">
                Truss by Chris Light
              </a>{" "}
              (crop under{" "}
              <a href="https://creativecommons.org/licenses/by-sa/4.0/">
                CC BY-SA 4.0
              </a>
              ) ·{" "}
              <a href="https://commons.wikimedia.org/wiki/File:Waterfalls_in_forest_-_Bidar.jpg">
                Forest by Anonymous0006
              </a>{" "}
              and{" "}
              <a href="https://commons.wikimedia.org/wiki/File:Laptop_Programmcode.jpg">
                Laptop by Negative Space
              </a>{" "}
              (CC0).
            </small>
          </details>
        </footer>
      </div>
      <dialog
        ref={modal}
        onCancel={(event) => {
          event.preventDefault();
          dismiss();
        }}
        onTouchStart={(e) => {
          finger.current = e.touches[0].clientX;
        }}
        onTouchEnd={(e) => {
          if (e.changedTouches[0].clientX - finger.current > 95) dismiss();
        }}
        aria-labelledby="dialogTitle"
      >
        <button aria-label="Close" className="round close" onClick={dismiss}>
          <Icon name="close" />
        </button>
        {plan || manual ? (
          <article>
            {plan && (
              <Image
                alt=""
                className="expanded-media"
                src={picture(plan)}
                width={700}
                height={340}
              />
            )}
            <small>Blueprint preview</small>
            <h2 id="dialogTitle">{plan?.title || "Manual plan"}</h2>
            {manual && (
              <>
                <p>{idea}</p>
                <strong>{goal}</strong>
                <p>{constraints}</p>
                <p>
                  Review these requirements manually.{" "}
                  {plan
                    ? "Steps follow your selected pattern."
                    : "No verified pattern selected."}
                </p>
              </>
            )}
            {plan && (
              <>
                <p>{plan.goal}</p>
                <b>{plan.path}</b>
                <p>
                  {plan.target} · {plan.hours} h · {plan.team} learner(s)
                </p>
              </>
            )}
            <ol>
              {(
                plan?.steps || [
                  "Define your inputs and success criteria.",
                  "Check feasibility with a mentor.",
                  "Plan a repeatable test.",
                ]
              ).map((step) => (
                <li key={step}>{step}</li>
              ))}
            </ol>
            {plan && <p>{plan.risk}</p>}
            {manual && (
              <button
                className="button solid"
                onClick={() => {
                  setPlan(null);
                  setManual(false);
                }}
              >
                Edit requirements
              </button>
            )}
            {plan?.mode === "Hardware" && (
              <a
                className="button glass"
                href="#kit"
                onClick={(event) => {
                  event.preventDefault();
                  modal.current?.close();
                  history.replaceState(
                    { ...history.state, kitsuePreview: false },
                    "",
                    "#kit",
                  );
                  document.getElementById("kit")?.scrollIntoView();
                }}
              >
                Compare boards
              </a>
            )}
          </article>
        ) : (
          <form
            onSubmit={(ev) => {
              ev.preventDefault();
              if (!idea.trim()) return;
              setPlan(catalog.plans.find((p) => p.id === pattern) || null);
              setManual(true);
            }}
          >
            <small>Idea Studio</small>
            <h2 id="dialogTitle">I have an idea</h2>
            <p>Private preview in this tab. Reloading clears your draft.</p>
            <label>
              Original idea
              <textarea
                name="concept"
                required
                maxLength={1500}
                value={idea}
                onChange={(e) => setIdea(e.target.value)}
              />
            </label>
            <label>
              Goal and desired output
              <input
                name="goal"
                required
                maxLength={200}
                value={goal}
                onChange={(e) => setGoal(e.target.value)}
              />
            </label>
            <label>
              Time, budget and equipment
              <textarea
                name="limits"
                maxLength={500}
                value={constraints}
                onChange={(e) => setConstraints(e.target.value)}
              />
            </label>
            <label>
              Starting pattern
              <select
                name="pattern"
                value={pattern}
                onChange={(e) => setPattern(e.target.value)}
              >
                <option value="">Manual plan</option>
                {catalog.plans.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.title}
                  </option>
                ))}
              </select>
            </label>
            <button
              className="button solid"
              disabled={!idea.trim() || !goal.trim()}
            >
              Preview blueprint <Icon name="arrow" />
            </button>
          </form>
        )}
      </dialog>
    </main>
  );
}

function Kit({
  owned,
  setOwned,
}: {
  owned: boolean;
  setOwned: (v: boolean) => void;
}) {
  const [sorted, sort] = useState(false),
    [wifi, setWifi] = useState(false),
    [status, setStatus] = useState("");
  const board = wifi ? esp : uno;
  const lines = Object.entries(board.bom).map(([model, qty]) => {
    const part = catalog.parts[model as Part];
    const have =
      model === "pc" || model === "ide" || (model === "uno" && owned);
    return {
      model,
      part,
      have,
      qty,
      total: part.price === null ? null : part.price * qty,
    };
  });
  const due = lines.reduce((s, r) => (r.have ? s : s + (r.total ?? 0)), 0);
  const saved = lines.reduce((s, r) => (r.have ? s + (r.total ?? 0) : s), 0);
  const alternative = wifi ? uno : esp;
  const incomplete = lines.some((r) => !r.have && r.total === null);
  const missingAlternative = Object.keys(alternative.bom).some(
    (id) =>
      id !== "pc" &&
      id !== "ide" &&
      !(id === "uno" && owned) &&
      catalog.parts[id as Part].price === null,
  );
  const delta =
    incomplete || missingAlternative
      ? null
      : Object.entries(alternative.bom).reduce(
          (sum, [id, n]) =>
            sum +
            (id === "uno" && owned
              ? 0
              : (catalog.parts[id as Part].price ?? 0) * n),
          0,
        ) - due;
  async function verify() {
    const request = {
      query: board.title,
      inventory: lines
        .filter((r) => r.have)
        .map((r) => ({ model: r.model, count: r.qty, confirmed: true })),
    };
    setStatus("Checking…");
    try {
      const response = await fetch("http://127.0.0.1:8000/v1/discover", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(request),
        signal: AbortSignal.timeout(4000),
      });
      if (!response.ok) throw Error();
      const [row] = await response.json();
      setStatus(
        row.quote.known_due === due && row.quote.remaining !== null
          ? "Local API confirms this estimate."
          : "Estimate mismatch. Check the catalogue version.",
      );
    } catch {
      setStatus(
        "Local API unavailable. The built-in estimate still works. Start the API and retry.",
      );
    }
  }

  const tokens = [
    ...lines.map(({ model, have, part }) => ({
      model,
      name: part.name,
      group: have ? 0 : 1,
    })),
    { model: "case", name: "Custom enclosure", group: 2 },
  ];
  return (
    <section className="wrap workbench" id="kit">
      <div className="duo">
        <div>
          <h2>
            My Kit<em>.</em>
          </h2>
          <p>
            Build a tally counter. Start with a computer and Arduino IDE, then
            add the parts you have.
          </p>
          <label className="toggle">
            <input
              name="owned-uno"
              type="checkbox"
              disabled={status === "Checking…"}
              checked={owned}
              onChange={() => {
                setOwned(!owned);
                setStatus("");
                sort(true);
              }}
            />
            I own an Arduino Uno R3
          </label>
          <button className="button solid" onClick={() => sort(!sorted)}>
            <Icon name="parts" />
            {sorted ? "Scatter parts" : "Group parts"}
          </button>
        </div>
        <div>
          <div className="sorter" data-sorted={sorted}>
            {["Owned", "Required", "Optional"].map((n) => (
              <b key={n}>{n}</b>
            ))}
            {tokens.map(({ model, name, group }, i) => {
              const order = tokens
                .slice(0, i)
                .filter((t) => t.group === group).length;
              return (
                <span
                  key={model}
                  title={name}
                  role="img"
                  aria-label={name}
                  style={{
                    left:
                      (sorted
                        ? group * 33 + 10
                        : [11, 33, 62, 80, 19, 49, 73, 38][i]) + "%",
                    top:
                      (sorted
                        ? 18 + order * 16
                        : [18, 30, 10, 33, 61, 53, 70, 80][i]) + "%",
                    transform:
                      "rotate(" + (sorted ? 0 : ((i % 3) - 1) * 21) + "deg)",
                  }}
                >
                  {model === "uno" || model === "esp" ? (
                    <Image alt="" src={picture(board)} width={90} height={58} />
                  ) : (
                    <>
                      <Icon
                        name={
                          model === "pc"
                            ? "sandbox"
                            : model === "ide"
                              ? "code"
                              : model === "case"
                                ? "kit"
                                : model === "bread"
                                  ? "parts"
                                  : model === "button"
                                    ? "today"
                                    : "progress"
                        }
                      />
                      {
                        (
                          {
                            usb: "USB-B",
                            micro: "Micro-B",
                            pc: "PC",
                            ide: "IDE",
                            bread: "Board",
                            jumper: "Jumpers",
                            lead: "Leads",
                            button: "Switch",
                            case: "Case",
                          } as Record<string, string>
                        )[model]
                      }
                    </>
                  )}
                </span>
              );
            })}
          </div>
        </div>
      </div>
      <div className="duo swap">
        <div>
          <h3>Smart Swap</h3>
          <p>
            Compare two supported builds. These boards need different wiring and
            code.
          </p>
          <div className="switch">
            {[uno, esp].map((p, i) => (
              <button
                key={p.id}
                aria-pressed={p.id === board.id}
                disabled={status === "Checking…"}
                onClick={() => {
                  setWifi(!!i);
                  sort(true);
                  setStatus("");
                }}
              >
                <Image alt="" src={picture(p)} width={230} height={126} />
                {i ? "ESP32 + Wi-Fi" : "Uno · local"}
              </button>
            ))}
          </div>
          <p>
            <strong>{board.path}</strong>
            <br />
            {board.target}
          </p>
          <small>
            {wifi
              ? "3.3 V · Micro-B · female–male leads · network scan only"
              : "5 V · USB-B · male–male jumpers · no onboard Wi-Fi"}
          </small>
          <button
            className="under"
            disabled={status === "Checking…"}
            onClick={() => {
              setWifi(!wifi);
              sort(true);
              setStatus("");
            }}
          >
            Switch to {wifi ? "Uno" : "ESP32"} ·{" "}
            {delta === null
              ? "Difference unknown"
              : currency(Math.abs(delta)) +
                (delta < 0 ? " less" : " more")}{" "}
            <Icon name="swap" />
          </button>
        </div>
        <div className="receipt">
          <div className="total" aria-live="polite" key={board.id + owned}>
            <span>
              To buy
              <strong>
                {currency(due)}
                {incomplete && " + unpriced"}
              </strong>
            </span>
            <span>
              Avoided<strong>{currency(saved)}</strong>
            </span>
          </div>
          {lines.map((r) => (
            <div className="line" key={r.model}>
              {r.part.name} × {r.qty}
              <b>
                {r.have
                  ? "Owned"
                  : r.total === null
                    ? "Unknown"
                    : currency(r.total)}
              </b>
            </div>
          ))}
          <small>INR estimates · Optional enclosure price unknown.</small>
          <button
            className="under"
            disabled={status === "Checking…"}
            onClick={verify}
          >
            Check with local API <Icon name="retry" />
          </button>
          <small role="status">{status}</small>
        </div>
      </div>
    </section>
  );
}
const stages = [
  ["Idea", "sketch", "How many times did I press the switch?"],
  ["Plan", "board", uno.path],
  [
    "Gather",
    "tray",
    "Uno, momentary switch, breadboard, jumper pair and USB data cable.",
  ],
  [
    "Assemble",
    "pulse",
    "With power off, connect the switch to D2 and ground. Check for shorts before using USB.",
  ],
  [
    "Test",
    "code",
    "Read the serial monitor at 115200. Compare ten presses with the actual count.",
  ],
  [
    "Present",
    "studio",
    "Share the observations and build notes from your counter.",
  ],
];
function Journey() {
  const [step, setStep] = useState(0);
  return (
    <section data-scene className="wrap journey" id="journey">
      <div className="duo">
        <div className="depth">
          <Image
            key={step}
            alt=""
            src={"/" + stages[step][1] + ".webp"}
            width={630}
            height={600}
          />
          <span className="glass">Pocket tally counter · {step + 1} / 6</span>
        </div>
        <div>
          <h2>
            Build journey<em>.</em>
          </h2>
          <div className="actions steps">
            {stages.map(([name], i) => (
              <button
                key={name}
                aria-pressed={step === i}
                onClick={() => setStep(i)}
              >
                {name}
              </button>
            ))}
          </div>
          <p aria-live="polite" key={step}>
            {stages[step][2]}
          </p>
          <button
            className="button solid"
            onClick={() => setStep((step + 1) % 6)}
          >
            Next stage <Icon name="arrow" />
          </button>
        </div>
      </div>
    </section>
  );
}
function Demo() {
  const [tag, setTag] = useState(-1),
    [large, expand] = useState(false);
  return (
    <section className="demo" id="demo" data-scene>
      <div className="wrap">
        <h2>
          Experience Kitsue<em>.</em>
        </h2>
        <p>
          Browser demo · Inspect a concept rover. The Android app adds saved
          projects, a journal and an experimental camera lab. Optional AR tracks
          a printed reference. Placement needs your own check.
        </p>
        <figure className={large ? "big" : ""}>
          <Image
            alt="Exploded rover illustration"
            src="/rover-small.webp"
            width={600}
            height={425}
          />
          <div>
            <button
              aria-expanded={large}
              className="button glass"
              onClick={() => expand(!large)}
            >
              {large ? "Collapse" : "Expand demo"}{" "}
              <Icon name={large ? "remove" : "add"} />
            </button>
            {tags.map(([label], i) => (
              <button
                key={label}
                className="button glass"
                aria-pressed={tag === i}
                onClick={() => {
                  setTag(i === tag ? -1 : i);
                  expand(true);
                }}
              >
                <Icon name={tag === i ? "remove" : "add"} />
                {label}
              </button>
            ))}
          </div>
          <figcaption aria-live="polite">
            {tag < 0 ? "Choose a part to inspect it." : tags[tag][1]}
          </figcaption>
        </figure>
        <a className="under" href="#kit">
          Try the live cost check <Icon name="arrow" />
        </a>
      </div>
    </section>
  );
}
