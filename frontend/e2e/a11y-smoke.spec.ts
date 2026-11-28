import { test, expect } from "@playwright/test";
import AxeBuilder from "@axe-core/playwright";

test.describe("AbhiOS UI QA smoke", () => {
  test("auth screen is reachable and has no critical axe violations", async ({ page }) => {
    await page.goto("/auth");
    await expect(page.getByRole("heading", { name: /Your life\. Your work\. Your growth\./i })).toBeVisible();

    const results = await new AxeBuilder({ page }).withTags(["wcag2a", "wcag2aa"]).analyze();
    const critical = results.violations.filter((v) => v.impact === "critical" || v.impact === "serious");
    expect(critical, JSON.stringify(critical, null, 2)).toEqual([]);
  });

  test("auth supports sign-in mode for returning users", async ({ page }) => {
    await page.addInitScript(() => {
      localStorage.setItem("abhios-has-account", "1");
    });
    await page.goto("/auth");
    await expect(page.getByRole("button", { name: "Sign in" })).toBeVisible();
  });

  test("auth create-account mode is available for first visit", async ({ page }) => {
    await page.addInitScript(() => {
      localStorage.clear();
    });
    await page.goto("/auth");
    await expect(page.getByRole("button", { name: "Create account" })).toBeVisible();
  });
});
