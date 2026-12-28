"use client";
export default function ErrorView({ reset }: { reset: () => void }) {
  return (
    <main className="wrap reference">
      <h1>Something didn’t load.</h1>
      <button className="button solid" onClick={reset}>
        Try again
      </button>
    </main>
  );
}
