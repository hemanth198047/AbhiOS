import { test, expect } from "@playwright/test";

test.describe("AbhiOS authenticated smoke", () => {
  test("register, land on Today, open Tasks and Calendar", async ({ page }) => {
    const email = `e2e-${Date.now()}@example.com`;
    await page.goto("/auth");
    await page.getByLabel(/email/i).fill(email);
    await page.getByLabel(/password/i).fill("password123");
    const nameField = page.getByLabel(/display name|name/i);
    if (await nameField.count()) {
      await nameField.first().fill("E2E User");
    }
    await page.getByRole("button", { name: /Create account|Register|Sign up/i }).click();

    await expect(page.getByRole("heading", { name: /Good (morning|afternoon|evening)/i })).toBeVisible({
      timeout: 20_000,
    });

    await page.locator(".primary-nav, .sidebar-section").getByRole("link", { name: "Tasks", exact: true }).first().click();
    await expect(page.getByRole("heading", { name: "Tasks" })).toBeVisible();
    await page.getByLabel(/New task|Edit task/i).fill("E2E task");
    await page.getByRole("button", { name: /Add task/i }).click();
    await expect(page.locator(".list-item strong", { hasText: "E2E task" })).toBeVisible();

    await page.locator(".primary-nav").getByRole("link", { name: "Plan", exact: true }).click();
    await expect(page.getByRole("heading", { name: "Calendar" })).toBeVisible();
    await expect(page.getByRole("grid", { name: /Calendar for/i })).toBeVisible();

    await page.getByRole("button", { name: /notifications/i }).click();
    await expect(page.getByRole("heading", { name: "Notifications" })).toBeVisible();
  });
});
