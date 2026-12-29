"use client";
import Image from "next/image";
import { useEffect, useRef, useState } from "react";
import { Brand, Icon, Optics } from "./art";
const objects = ["truss", "gears", "board", "grow", "sketch", "pulse"];
export function Portal() {
  const stage = useRef<HTMLElement>(null);
  useEffect(() => {
    const el = stage.current!,
      scene = el.firstElementChild as HTMLElement;
    const motion = matchMedia("(prefers-reduced-motion: reduce)");
    let frame = 0;
    function draw() {
      frame = 0;
      const bounds = el.getBoundingClientRect(),
        height = scene.clientHeight;
      const p = motion.matches
        ? 0
        : Math.max(
            0,
            Math.min(1, -bounds.top / Math.max(1, bounds.height - height)),
          );
      const z = Math.min(1, p / 0.68),
        zoom = z * z * (3 - 2 * z),
        settle = Math.max(0, (p - 0.7) / 0.3);
      const vars = {
        zoom,
        settle,
        fade: Math.max(0, 1 - p * 2.8),
        reveal: Math.max(0, (p - 0.68) / 0.32),
      };
      for (const [key, value] of Object.entries(vars))
        scene.style.setProperty("--" + key, String(value));
    }
    const tick = () => {
      if (!frame) frame = requestAnimationFrame(draw);
    };
    draw();
    window.addEventListener("scroll", tick, { passive: true });
    window.addEventListener("resize", tick);
    motion.addEventListener("change", tick);
    return () => {
      cancelAnimationFrame(frame);
      window.removeEventListener("scroll", tick);
      window.removeEventListener("resize", tick);
      motion.removeEventListener("change", tick);
    };
  }, []);
  return (
    <section ref={stage} id="top" aria-label="Idea portal">
      <div className="portal">
        {objects.map((pic, i) => (
          <div className={"float f" + i} key={pic}>
            <Image
              src={"/" + pic + ".webp"}
              alt=""
              width={410}
              height={410}
              loading="eager"
              fetchPriority="low"
            />
          </div>
        ))}
        <div className="window">
          <Image
            src="/arm.webp"
            alt="Illustrative robotic arm at a sunlit workbench"
            fill
            priority
            fetchPriority="high"
            decoding="sync"
          />
        </div>
        <h1>
          <span>MAKE IT</span>{" "}
          <span>
            REAL<em>.</em>
          </span>
        </h1>
        <a className="button solid enter" href="#ideas">
          Explore projects <Icon name="arrow" />
        </a>
        <div className="arrival">
          <span>Project universe</span>
          <small>Robotic arm · Concept study</small>
        </div>
      </div>
    </section>
  );
}
const links = [
  ["ideas", "Explore"],
  ["studio", "Studio"],
  ["kit", "My Kit"],
  ["lens", "Lens"],
  ["journey", "Build"],
];
export function Navigation() {
  const bar = useRef<HTMLElement>(null),
    toggle = useRef<HTMLButtonElement>(null);
  const [menu, setMenu] = useState(false),
    [active, setActive] = useState(0);
  useEffect(() => {
    const header = bar.current!,
      logo = header.querySelector(".joint")!,
      reduce = matchMedia("(prefers-reduced-motion: reduce)");
    let played = true;
    try {
      played = !!sessionStorage.getItem("kitsue-intro");
      sessionStorage.setItem("kitsue-intro", "1");
    } catch {}
    const animations: Animation[] = [];
    if (!played && !location.hash && !reduce.matches && scrollY < 5) {
      const r = logo.getBoundingClientRect(),
        x = innerWidth / 2 - r.left - r.width / 2,
        y = innerHeight / 2 - r.top - r.height / 2;
      const center = "translate(" + x + "px," + y + "px) scale(2.6)";
      animations.push(
        logo.animate(
          [
            { transform: center },
            { transform: center, offset: 0.34 },
            { transform: "none" },
          ],
          { duration: 900, easing: "cubic-bezier(.4,0,.18,1)" },
        ),
      );
      Array.from(logo.children).forEach((p, i) =>
        animations.push(
          p.animate(
            [
              {
                transform: "translateY(" + [-12, 12, 0][i] + "px)",
                opacity: 0,
              },
              { transform: "none", opacity: 1 },
            ],
            { duration: 340 },
          ),
        ),
      );
      const hero = document.querySelector(".portal");
      if (hero)
        animations.push(
          hero.animate(
            [
              { opacity: 0.09 },
              { opacity: 0.09, offset: 0.34 },
              { opacity: 1 },
            ],
            { duration: 690 },
          ),
        );
    }
    const skip = () => animations.forEach((a) => a.cancel());
    const sync = () => {
      let n = 0;
      links.forEach(([id], i) => {
        const area = document.getElementById(id);
        if (area && area.getBoundingClientRect().top < innerHeight * 0.45)
          n = i;
      });
      setActive(n);
    };
    const close = () => setMenu(false);
    const key = (e: KeyboardEvent) => {
      skip();
      if (
        e.key === "Escape" &&
        toggle.current?.getAttribute("aria-expanded") === "true"
      ) {
        close();
        toggle.current?.focus();
      }
    };
    const hit = (ev: PointerEvent) => {
      skip();
      if (!header.contains(ev.target as Node)) close();
    };
    // A fragment can be resolved while the streamed page is still hidden.
    // Reapply it once when the section has layout, preserving a restored scroll.
    if (location.hash && scrollY === 0) {
      document
        .getElementById(location.hash.slice(1))
        ?.scrollIntoView({ behavior: "instant" });
    }
    sync();
    window.addEventListener("scroll", sync, { passive: true });
    window.addEventListener("scroll", skip, { once: true });
    window.addEventListener("resize", skip);
    window.addEventListener("keydown", key);
    window.addEventListener("pointerdown", hit);
    window.addEventListener("popstate", close);
    return () => {
      skip();
      window.removeEventListener("scroll", sync);
      window.removeEventListener("scroll", skip);
      window.removeEventListener("resize", skip);
      window.removeEventListener("keydown", key);
      window.removeEventListener("pointerdown", hit);
      window.removeEventListener("popstate", close);
    };
  }, []);
  return (
    <>
      <Optics />
      <a className="skip" href="#ideas">
        Skip to projects
      </a>
      <header ref={bar} className="bar glass">
        <Brand />
        <nav
          id="routes"
          aria-label="Main"
          className={menu ? "expanded" : ""}
          onClick={() => setMenu(false)}
        >
          <i
            className="bubble"
            style={{ transform: "translateX(" + 100 * active + "%)" }}
          />
          {links.map(([id, label], i) => (
            <a
              key={id}
              href={"#" + id}
              aria-current={i === active ? "location" : undefined}
            >
              {label}
            </a>
          ))}
        </nav>
        <a className="button solid" href="#demo" onClick={() => setMenu(false)}>
          Try demo <Icon name="arrow" />
        </a>
        <button
          ref={toggle}
          className="mobile round"
          aria-label={menu ? "Close menu" : "Menu"}
          aria-controls="routes"
          aria-expanded={menu}
          onClick={() => setMenu(!menu)}
        >
          <Icon name={menu ? "close" : "menu"} />
        </button>
      </header>
    </>
  );
}
