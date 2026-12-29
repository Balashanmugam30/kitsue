import { test, expect } from "@playwright/test";
import AxeBuilder from "@axe-core/playwright";

test("cold, warm, responsive and accessible", async ({ page }, info) => {
  const errors: string[] = [];
  page.on("pageerror", (err) => errors.push(err.message));
  page.on("console", (m) => {
    if (m.type() === "error") errors.push(m.text());
  });
  const metrics = [];
  for (let n = 0; n < 2; n++) {
    await page.goto("/", { waitUntil: "networkidle" });
    await page.evaluate(() => document.fonts.ready);
    await expect(page.getByRole("heading", { level: 1 })).toBeVisible();
    metrics.push(
      await page.evaluate(() => ({
        bytes: performance
          .getEntriesByType("resource")
          .reduce(
            (sum, x) => sum + (x as PerformanceResourceTiming).transferSize,
            0,
          ),
        requests: performance.getEntriesByType("resource").length,
        load: Math.round(
          (
            performance.getEntriesByType(
              "navigation",
            )[0] as PerformanceNavigationTiming
          ).loadEventEnd,
        ),
      })),
    );
  }
  console.log(info.project.name, JSON.stringify(metrics));
  const mobile = info.project.name === "mobile";
  if (mobile)
    expect(
      await page
        .locator(".portal")
        .evaluate((el) => getComputedStyle(el).animationName),
    ).toBe("none");
  await page.waitForTimeout(850);
  await page.screenshot({
    path: "../../reports/K03/evidence/" + info.project.name + ".png",
  });
  for (const [width, height] of [
    [320, 700],
    [360, 800],
    [390, 844],
    [430, 932],
    [1024, 768],
    [1440, 900],
    [1920, 1080],
    [768, 1024],
    [900, 440],
    [1280, 840],
  ]) {
    await page.setViewportSize({ width, height });
    expect(
      await page.evaluate(
        () => document.documentElement.scrollWidth <= innerWidth,
      ),
    ).toBeTruthy();
  }
  for (const delta of [100, 110, 3400, -150, -4300]) {
    await page.mouse.wheel(0, delta);
    await page.waitForTimeout(150);
  }
  await page.setViewportSize(
    mobile ? { width: 390, height: 844 } : { width: 1440, height: 940 },
  );
  const other = await page.context().newPage();
  await other.bringToFront();
  await page.bringToFront();
  await other.close();
  const audit = await new AxeBuilder({ page }).analyze();
  expect(
    audit.violations.map((v) => [v.id, v.nodes.map((n) => n.target)]),
  ).toEqual([]);
  expect(errors).toEqual([]);
});
test("explore and keyboard preview", async ({ page }) => {
  await page.goto("/");
  await page.getByRole("button", { name: "Enclosure" }).click();
  await expect(page.locator("figcaption")).toContainText("vented");
  await page.getByRole("link", { name: "Find an idea" }).click();
  await page.getByRole("searchbox").fill("Does not exist");
  await page.getByText("Reset search").click();
  await page.getByLabel("Project type").selectOption("Experiment");
  await expect(page.locator(".sample")).toHaveCount(1);
  await page.locator(".sample").focus();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("dialog")).toContainText("XOR");
  await page.keyboard.press("Escape");
  await expect(page.locator(".sample")).toBeFocused();
  await page.goto("/reference");
  await expect(page.locator(".reference>div a")).toHaveCount(42);
  expect(
    (await new AxeBuilder({ page }).analyze()).violations.map((v) => v.id),
  ).toEqual([]);
});
test("private draft survives edits", async ({ page }) => {
  await page.goto("/");
  await page.getByRole("button", { name: "I have an idea" }).first().click();
  await page.getByLabel("Original idea").fill("Fixture concept");
  await page.getByLabel("Goal and desired output").fill("Prototype");
  await page.getByText("Preview blueprint").click();
  await expect(page.getByRole("dialog")).toContainText("Manual plan");
  await page.getByText("Edit requirements").click();
  await expect(page.getByLabel("Original idea")).toHaveValue("Fixture concept");
  await page.getByLabel("Starting pattern").selectOption("rain");
  await page.getByText("Preview blueprint").click();
  await expect(page.getByRole("dialog")).toContainText("Rainfall");
});
test("budget, variants, offline recovery", async ({ page }) => {
  await page.goto("/#kit");
  const due = page.locator(".total strong").first();
  await expect(due).toHaveText("₹210");
  await page.getByRole("checkbox").uncheck();
  await expect(due).toHaveText("₹860");
  await page.getByRole("button", { name: "ESP32 + Wi-Fi" }).click();
  await expect(due).toHaveText("₹724");
  await expect(page.getByText(/GND → switch → IO18/)).toBeVisible();
  const verify = page.getByText("Check with local API");
  await page.route("**/v1/discover", (route) => route.abort());
  await verify.click();
  await expect(page.getByText(/API unavailable/)).toBeVisible();
  await page.unroute("**/v1/discover");
  await verify.click();
  await expect(page.getByText(/API confirms/)).toBeVisible();
});
test("portal continuity, regrouping, history and mobile menu", async ({
  page,
}, info) => {
  await page.goto("/");
  const portal = page.locator(".window");
  await expect(portal).toBeVisible();
  const measure = () =>
    portal.evaluate((el) => el.getBoundingClientRect().width);
  const before = await measure();
  expect(before).toBeGreaterThan(0);
  await page.mouse.wheel(0, 560);
  if (info.project.name === "desktop") {
    await expect.poll(measure).toBeGreaterThan(before);
    await page.mouse.wheel(0, -560);
    await expect.poll(measure).toBeCloseTo(before, 1);
  } else {
    await page.getByRole("button", { name: "Menu" }).tap();
    await page.keyboard.press("Escape");
    await expect(page.locator("#routes")).toBeHidden();
  }
  await page.getByText("Group parts", { exact: true }).click();
  await expect(page.locator(".sorter")).toHaveAttribute("data-sorted", "true");
  await page.locator(".sample").first().click();
  await page.goBack();
  await expect(page.getByRole("dialog")).toBeHidden();
  await page.goto("/missing");
  await expect(page.getByText(/404/)).toBeVisible();
});

test("privacy navigation preserves a direct link and restores focus", async ({
  page,
}) => {
  const failures: string[] = [];
  page.on("pageerror", (error) => failures.push(error.message));
  page.on("console", (message) => {
    if (message.type() === "error") failures.push(message.text());
  });
  await page.goto("/#kit");
  await expect(page.locator('#routes a[href="#kit"]')).toHaveAttribute(
    "aria-current",
    "location",
  );
  const card = page.locator(".sample").first();
  await card.focus();
  await page.keyboard.press("Enter");
  await expect(page.getByRole("dialog")).toBeVisible();
  await page.keyboard.press("Escape");
  await expect(card).toBeFocused();
  await page.getByRole("link", { name: "Privacy" }).click();
  await expect(page.getByRole("heading", { name: "Privacy" })).toBeVisible();
  await page.goBack();
  await expect(page).toHaveURL(/\/#kit$/);
  await page.goForward();
  await expect(page.getByRole("heading", { name: "Privacy" })).toBeVisible();
  expect(failures).toEqual([]);
});
test("Local planner uses the loopback API and recovers", async ({ page }) => {
  const errors: string[] = [];
  page.on("pageerror", (e) => errors.push(e.message));
  await page.goto("/#ideas");
  const planner = page.locator(".planner");
  await planner.locator("summary").first().click();
  await planner.getByLabel("Working equipment").selectOption("range");
  await planner.getByLabel("Optional idea").fill("ultrasonic range finder");
  await page.route("**/v2/recommend", (route) => route.abort());
  await planner.getByRole("button", { name: "Compare plans" }).click();
  await expect(planner.getByText(/Matching unavailable/)).toBeVisible();
  await page.unroute("**/v2/recommend");
  await planner.getByRole("button", { name: "Retry matching" }).click();
  await expect(planner.getByText(/30 plans ranked/)).toBeVisible();
  await expect(planner.getByText(/Keep ESP32/)).toBeVisible();
  await expect(
    planner
      .locator("summary")
      .filter({ hasText: "Ultrasonic range notebook · proposed" }),
  ).toBeVisible();
  const result = planner
    .locator("summary")
    .filter({ hasText: /Ultrasonic range notebook .*₹100/ });
  await result.click();
  await expect(planner.getByText("Read project source").first()).toBeVisible();
  expect(
    (
      await new AxeBuilder({ page }).include(".planner").analyze()
    ).violations.map((v) => v.id),
  ).toEqual([]);
  await planner.getByLabel("ESP32 tally requirement").selectOption("no");
  await planner.getByRole("button", { name: "Compare plans" }).click();
  await expect(planner.getByText(/Switch with changes/)).toBeVisible();
  expect(errors).toEqual([]);
});

test("K03 prevents unsupported matches and preserves keyboard retry", async ({
  page,
}) => {
  // Fragment navigation can move focus during a key press. Direct links are
  // covered above. Start this keyboard journey after navigation has settled.
  await page.goto("/");
  await page.waitForFunction(() => sessionStorage.getItem("kitsue-intro"));
  const planner = page.locator(".planner");
  const summary = planner.locator("summary").first();
  await summary.focus();
  await expect(summary).toBeFocused();
  await page.keyboard.press("Enter");
  await expect(planner).toHaveAttribute("open", "");
  const idea = planner.getByLabel("Optional idea");
  await idea.fill("230 V counter");
  const compare = planner.getByRole("button", { name: "Compare plans" });
  await compare.click();
  await expect(planner.getByText(/30 plans ranked/)).toBeVisible();
  await expect(
    planner.locator("summary").filter({ hasText: /proposed/ }),
  ).toHaveCount(0);
  await summary.click();
  await summary.click();
  await expect(idea).toHaveValue("230 V counter");
  await idea.fill("Uno Wi Fi counter");
  await compare.click();
  await expect(planner.getByText(/Clarify whether native/)).toBeVisible();
  await page.locator("html").evaluate((el) => {
    el.style.fontSize = "200%";
  });
  await expect
    .poll(() =>
      page.evaluate(
        () => document.documentElement.scrollWidth <= innerWidth + 1,
      ),
    )
    .toBe(true);
});


test("planner honours a keyboard open before hydration", async ({ page }) => {
  let release!: () => void;
  const gate = new Promise<void>((resolve) => {
    release = resolve;
  });
  await page.route("**/_next/static/**/*.js*", async (route) => {
    await gate;
    await route.continue();
  });
  const planner = page.locator(".planner");
  try {
    await page.goto("/", { waitUntil: "commit" });
    await page.waitForFunction(() => document.readyState !== "loading");
    const summary = planner.locator("summary").first();
    await expect(summary).toBeVisible();
    await summary.scrollIntoViewIfNeeded();
    await summary.focus();
    await expect(summary).toBeFocused();
    await page.keyboard.press("Enter");
    await expect(planner).toHaveAttribute("open", "");
  } finally {
    release();
  }
  await page.waitForLoadState("load");
  await expect(planner.getByLabel("Optional idea")).toBeVisible();
});
