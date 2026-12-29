"use client";
import { useCallback, useState } from "react";
import type { FormEvent } from "react";

type Pick = {
  id: string;
  title: string;
  band: string;
  blockers: string[];
  steps: string[];
  tests: string[];
  source: string;
  risk: string;
  path: string;
  learn: string[];
  quote: { known_due: number; remaining: number | null; saved: number };
};
type Draft = {
  patterns: { title: string; steps: string[]; tests: string[]; path: string }[];
  missing: string[];
  clarification: string;
  unmatched: string[];
  unsupported: string[];
};
type Option = { status: string; reason: string; difference?: number | null };
type Results = { plans: Pick[]; draft: Draft | null; option: Option };
const money = (n: number) => "₹" + (n / 100).toLocaleString("en-IN");
async function read<T>(path: string, body: unknown): Promise<T> {
  const r = await fetch("http://127.0.0.1:8000/v2/" + path, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    signal: AbortSignal.timeout(4500),
    body: JSON.stringify(body),
  });
  if (!r.ok) throw Error();
  return await r.json();
}
export function Planner({ owned }: { owned: boolean }) {
  const [opened, setOpened] = useState(false);
  // The browser can open a native disclosure before React handles toggle.
  const syncDisclosure = useCallback((node: HTMLDetailsElement | null) => {
    if (node?.open) setOpened(true);
  }, []);
  const [pending, setPending] = useState(false),
    [failed, setFailed] = useState(false),
    [results, setResults] = useState<Results | null>(null);
  async function submit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const f = new FormData(event.currentTarget);
    const field = (name: string) => String(f.get(name) || "").trim();
    const hardware = field("kit");
    const inventory = [
      "pc",
      "ide",
      "python",
      ...(hardware === "computer" ? [] : ["uno"]),
      ...(hardware === "range" ? ["bread", "ultrasonic", "jumper"] : []),
    ].map((model) => ({
      model,
      count: model === "jumper" ? 4 : 1,
      confirmed: true,
    }));
    const profile = {
      preferences: {
        interests: field("interest") ? [field("interest")] : [],
        budget: Number(field("budget")) * 100,
        hours: Number(field("hours")),
      },
      inventory,
    };
    setFailed(false);
    setPending(true);
    setResults(null);
    try {
      const [plans, option, draft] = await Promise.all([
        read<Pick[]>("recommend", profile),
        read<Option>("alternative", {
          ...profile,
          project: "esp",
          candidate: "uno",
          retain_wifi: field("wifi") === "yes",
        }),
        field("idea") ? read<Draft>("plan", { idea: field("idea") }) : null,
      ]);
      setResults({ plans, option, draft });
    } catch {
      setFailed(true);
    } finally {
      setPending(false);
    }
  }
  return (
    <details
      className="planner"
      ref={syncDisclosure}
      onToggle={(event) => syncDisclosure(event.currentTarget)}
    >
      <summary>Find a project for my kit</summary>
      {opened && (
        <>
          <p>
            Compare 30 plans with the local API. This example includes a
            computer, Arduino IDE and Python. Only these demo inputs are sent
            when you submit.
          </p>
          <form
            onSubmit={submit}
            onChange={() => {
              setResults(null);
              setFailed(false);
            }}
          >
            <fieldset disabled={pending}>
              <label>
                Interest
                <input name="interest" maxLength={100} placeholder="Robotics" />
              </label>
              <label>
                Budget in rupees
                <input
                  name="budget"
                  type="number"
                  required
                  min="0"
                  max="1000000"
                  defaultValue="300"
                />
              </label>
              <label>
                Available hours
                <input
                  name="hours"
                  type="number"
                  required
                  min="1"
                  max="999"
                  defaultValue="8"
                />
              </label>
              <label>
                Working equipment
                <select name="kit" defaultValue={owned ? "uno" : "computer"}>
                  <option value="computer">Computer only</option>
                  <option value="uno">Computer and Uno R3</option>
                  <option value="range">
                    Add HC-SR04, breadboard and 4 jumpers to Uno
                  </option>
                </select>
              </label>
              <label>
                ESP32 tally requirement
                <select name="wifi">
                  <option value="yes">Keep native Wi-Fi</option>
                  <option value="no">Local counting is enough</option>
                </select>
              </label>
              <label>
                Optional idea
                <input
                  name="idea"
                  maxLength={300}
                  placeholder="An ultrasonic range finder"
                />
              </label>
            </fieldset>
            <button type="submit" disabled={pending} className="button solid">
              {pending
                ? "Checking…"
                : failed
                  ? "Retry matching"
                  : "Compare plans"}
            </button>
          </form>
          <div role="status">
            {failed
              ? "Matching unavailable. Check the local API and retry. The eight featured builds are still available."
              : results
                ? results.plans.length + " plans ranked by fit and reuse."
                : ""}
          </div>
          {results && (
            <div className="matches">
              <h3>Can I reuse an Uno R3?</h3>
              <p>
                {results.option.status === "incompatible"
                  ? "Keep ESP32."
                  : results.option.status === "changes"
                    ? "Switch with changes. "
                    : "No confirmed substitution. "}{" "}
                {results.option.reason}{" "}
                {results.option.difference != null &&
                  "Illustrative cost change " +
                    money(results.option.difference) +
                    ". Changing to Uno removes the Wi-Fi scan."}
              </p>
              {results.draft && (
                <>
                  <h3>Pattern suggestions</h3>
                  <p>
                    {results.draft.clarification ||
                      (results.draft.patterns.length
                        ? "Check the board and expected output."
                        : "No supported match. Keep a manual plan.")}{" "}
                    {results.draft.unmatched.length > 0 &&
                      "Unmatched words · " + results.draft.unmatched.join(", ")}
                  </p>
                  {results.draft.patterns.map((p) => (
                    <details key={p.title}>
                      <summary>{p.title} · proposed</summary>
                      <p>{p.path}</p>
                      <ol>
                        {p.steps.map((s) => (
                          <li key={s}>{s}</li>
                        ))}
                      </ol>
                      <p>{p.tests.join(" ")}</p>
                    </details>
                  ))}
                </>
              )}
              <h3>Projects by fit</h3>
              {results.plans.map((p) => (
                <details key={p.id}>
                  <summary>
                    {p.title} ·{" "}
                    {p.band === "purchase" ? "additional items" : p.band} ·{" "}
                    {money(p.quote.known_due)}
                    {p.quote.remaining === null ? " + unpriced" : ""}
                  </summary>
                  <p>
                    {p.path} · Reuse saves {money(p.quote.saved)}.{" "}
                    {p.blockers.length > 0 &&
                      "Check " + p.blockers.join(", ")}{" "}
                  </p>
                  <p>Learn · {p.learn.join(" · ")}</p>
                  <ol>
                    {p.steps.map((s) => (
                      <li key={s}>{s}</li>
                    ))}
                  </ol>
                  <p>Test · {p.tests.join(" · ")}</p>
                  <p>{p.risk}</p>
                  <a href={p.source}>Read project source</a>
                </details>
              ))}
            </div>
          )}
        </>
      )}
    </details>
  );
}
