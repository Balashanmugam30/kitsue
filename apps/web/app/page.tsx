"use client";
import Image from "next/image";
import { useRef, useState } from "react";
import { Icon, Brand } from "./art";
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
const journey = [
  "Discover",
  "Understand",
  "Plan",
  "Gather",
  "Build",
  "Validate",
  "Present",
];
const descriptions = [
  "Filter by time, difficulty and subject. Begin with a project pattern or write down your own idea.",
  "Trace the path from input to output. Check skills, risks and limits before you choose a design.",
  "Choose a starting pattern and turn its dependencies into ordered milestones.",
  "Check exact models against My Kit. Price only the missing quantities and flag unknown costs.",
  "Work through one step at a time with wiring references and editable starter code.",
  "Compare real measurements with your completion criteria. Keep test results tied to the revision you tested.",
  "Copy your project summary and recorded observations from Showcase. Planning suggestions stay separate from your evidence.",
];
function currency(x: number) {
  return "₹" + (x / 100).toLocaleString("en-IN");
}
export default function Home() {
  const [tag, setTag] = useState(-1),
    [menu, setMenu] = useState(false),
    [step, setStep] = useState(0);
  const [search, setSearch] = useState(""),
    [kind, setKind] = useState("All");
  const [plan, setPlan] = useState<Plan | null>(null),
    [idea, setIdea] = useState(""),
    [goal, setGoal] = useState(""),
    [constraints, setConstraints] = useState(""),
    [manual, setManual] = useState(false),
    [pattern, setPattern] = useState("");
  const modal = useRef<HTMLDialogElement>(null);
  function show(p: Plan | null) {
    setPlan(p);
    setManual(false);
    modal.current?.showModal();
  }
  const filtered = catalog.plans.filter(
    (p) =>
      (kind === "All" || p.mode === kind || p.kind === kind) &&
      [p.title, p.domain, p.skill, p.goal]
        .join(" ")
        .toLowerCase()
        .includes(search.toLowerCase().trim()),
  );
  return (
    <main id="top">
      <a href="#ideas" className="skip">
        Skip to projects
      </a>
      <div className="sky">
        <header className="wrap">
          <Brand />
          <nav
            aria-label="Main"
            className={menu ? "expanded" : ""}
            onClick={() => setMenu(false)}
          >
            <a href="#journey">How it works</a>
            <a href="#ideas">Explore projects</a>
            <a href="#kit">My Kit</a>
            <a href="#lens">Lens</a>
          </nav>
          <a href="#kit" className="button solid small">
            Try the demo <Icon name="arrow" />
          </a>
          <button
            aria-label="Menu"
            aria-expanded={menu}
            className="mobile"
            onClick={() => setMenu(!menu)}
          >
            <Icon name={menu ? "close" : "menu"} />
          </button>
        </header>
        <div className="wrap hero">
          <div className="intro">
            <div className="kicker">
              <span /> ENGINEERING PROJECT COMPANION
            </div>
            <h1>
              Your ideas.
              <br />
              <em>Made real.</em>
            </h1>
            <p>
              Find a project, plan your parts and build it step by step with
              Kitsue for Android.
            </p>
            <div className="ctas">
              <a className="button solid" href="#ideas">
                <Icon name="explore" />
                Find an idea
              </a>
              <button className="button glass" onClick={() => show(null)}>
                <Icon name="idea" />I have an idea
              </button>
            </div>
          </div>
          <figure className="stage">
            <div className="grid" />
            <picture className="rover">
              <source media="(max-width: 760px)" srcSet="/rover-small.webp" />
              <Image
                src="/rover.webp"
                alt="Exploded illustration of a wheeled rover with a frosted lid and exposed circuit board"
                width={1254}
                height={1249}
                loading="eager"
                fetchPriority="high"
              />
            </picture>
            {tags.map(([label], i) => (
              <button
                className={"pin glass pin" + i}
                key={label}
                aria-expanded={tag === i}
                onClick={() => setTag(tag === i ? -1 : i)}
              >
                <Icon name={tag === i ? "remove" : "add"} />
                {label}
              </button>
            ))}
            <figcaption aria-live="polite">
              {tag < 0 ? (
                <>
                  <span>FIG. 01</span> Autonomous rover · Concept
                </>
              ) : (
                tags[tag][1]
              )}
            </figcaption>
          </figure>
          <a className="scroll" href="#journey">
            <Icon name="arrow" />
            Scroll to discover
          </a>
        </div>
      </div>
      <section className="wrap journey" id="journey">
        <div className="eyebrow">01 / HOW IT WORKS</div>
        <h2>From a question to a working build.</h2>
        <div className="steps">
          {journey.map((s, i) => (
            <button
              key={s}
              aria-pressed={step === i}
              onClick={() => setStep(i)}
            >
              {s}
            </button>
          ))}
        </div>
        <div className="story" key={step} aria-live="polite">
          <strong>0{step + 1}</strong>
          <p>{descriptions[step]}</p>
          <button
            className="round"
            aria-label="Next stage"
            onClick={() => setStep((step + 1) % 7)}
          >
            <Icon name="arrow" />
          </button>
        </div>
      </section>
      <section id="ideas" className="wrap">
        <div className="eyebrow">02 / IDEA STUDIO</div>
        <h2>What will you make?</h2>
        <div className="toolbar">
          <label className="search">
            <Icon name="search" />
            <input
              type="search"
              aria-label="Search projects"
              placeholder="Search projects or skills"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
            />
          </label>
          <select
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
          <button className="button solid" onClick={() => show(null)}>
            <Icon name="idea" />I have an idea
          </button>
        </div>
        <div className="shelf">
          {filtered.map((p) => (
            <button className="sample" key={p.id} onClick={() => show(p)}>
              <Image
                loading="lazy"
                width={480}
                height={300}
                src={"/" + p.image + ".webp"}
                alt=""
              />
              <small>
                {p.domain} / {catalog.levels[p.level]} · {p.hours} h
              </small>
              <strong>
                {p.title}
                <Icon name="arrow" />
              </strong>
            </button>
          ))}
        </div>
        {!filtered.length && (
          <p role="status">
            No projects match.{" "}
            <button
              className="under"
              onClick={() => {
                setKind("All");
                setSearch("");
              }}
            >
              Reset search
            </button>
          </p>
        )}
      </section>
      <Kit />
      <section id="lens" className="wrap lens">
        <div className="aperture">
          <Icon name="lens" />
        </div>
        <div>
          <div className="eyebrow">04 / LENS</div>
          <h2>Look closer.</h2>
          <p>
            Open a local camera preview on Android. Part recognition and
            anchored assembly guidance are planned. Lens cannot verify a
            connection or certify safety.
          </p>
          <a href="#journey" className="under" onClick={() => setStep(6)}>
            See how to document your work <Icon name="arrow" />
          </a>
        </div>
      </section>
      <footer className="wrap">
        <Brand />
        <a href="/reference">Icon library</a>
        <a href="https://github.com/Balashanmugam30/kitsue">GitHub</a>
        <a href="#top">Back to top ↑</a>
        <small>
          Rover concept illustration. Cropped photos from Wikimedia Commons ·{" "}
          <a href="https://commons.wikimedia.org/wiki/File:Arduino_Uno_-_R3.jpg">
            Arduino Uno by SparkFun Electronics
          </a>{" "}
          (<a href="https://creativecommons.org/licenses/by/2.0/">CC BY 2.0</a>)
          ·{" "}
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
      </footer>
      <dialog ref={modal} aria-labelledby="dialogTitle">
        <button
          aria-label="Close"
          className="round close"
          onClick={() => modal.current?.close()}
        >
          <Icon name="close" />
        </button>
        {plan || manual ? (
          <article>
            <small>BLUEPRINT / PREVIEW</small>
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
                onClick={() => modal.current?.close()}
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
            <small>IDEA STUDIO</small>
            <h2 id="dialogTitle">I have an idea</h2>
            <p>Private preview in this tab. Reloading clears your draft.</p>
            <label>
              Original idea
              <textarea
                required
                maxLength={1500}
                value={idea}
                onChange={(e) => setIdea(e.target.value)}
              />
            </label>
            <label>
              Goal and desired output
              <input
                required
                maxLength={200}
                value={goal}
                onChange={(e) => setGoal(e.target.value)}
              />
            </label>
            <label>
              Time, budget and equipment
              <textarea
                maxLength={500}
                value={constraints}
                onChange={(e) => setConstraints(e.target.value)}
              />
            </label>
            <label>
              Starting pattern
              <select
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

function Kit() {
  const [owned, setOwned] = useState(true),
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
  return (
    <section className="workbench" id="kit">
      <div className="wrap compare">
        <div>
          <div className="eyebrow">03 / OWN IT FIRST</div>
          <h2>Start with what you own.</h2>
          <p>
            Try a tally counter with a computer and Arduino IDE already in your
            kit. Compare the parts for two builds.
          </p>
          <label className="toggle">
            <input
              type="checkbox"
              disabled={status === "Checking…"}
              checked={owned}
              onChange={() => {
                setOwned(!owned);
                setStatus("");
              }}
            />
            I own an Arduino Uno R3
          </label>
          <div className="switch">
            {[false, true].map((v) => (
              <button
                key={String(v)}
                disabled={status === "Checking…"}
                aria-pressed={wifi === v}
                onClick={() => {
                  setWifi(v);
                  setStatus("");
                }}
              >
                {v ? "ESP32 + Wi-Fi" : "Uno · local"}
              </button>
            ))}
          </div>
          <p>
            {board.path}
            <br />
            {board.target}
          </p>
          <small>
            Illustrative estimates in INR. Optional enclosure price unknown.
          </small>
        </div>
        <div className="receipt glass">
          <div className="total" aria-live="polite" key={board.id + owned}>
            <span>
              To buy<strong>{currency(due)}</strong>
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
          <button
            className="under"
            disabled={status === "Checking…"}
            onClick={verify}
          >
            Check with local API <Icon name="arrow" />
          </button>
          <small role="status">{status}</small>
        </div>
      </div>
    </section>
  );
}
