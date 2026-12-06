const { test, expect } = require('@playwright/test');

test.beforeEach(async ({ page }) => {
    await page.goto('/');
});

test('login rejects missing credentials and accepts a complete sign-in', async ({ page }) => {
    await page.getByRole('button', { name: 'Login' }).click();
    await expect(page.locator('#username')).toBeVisible();
    await expect(page.locator('#username')).toHaveAttribute('required', '');
    await expect(page.locator('#password')).toHaveAttribute('required', '');
    expect(await page.locator('#username').evaluate(input => input.checkValidity())).toBe(false);

    await page.locator('#username').fill('qa-user');
    await page.locator('#password').fill('qa-password');
    await page.getByRole('button', { name: 'Login' }).click();

    await expect(page.locator('#loginPage')).toHaveClass(/hidden/);
    await expect(page.locator('#appPage')).not.toHaveClass(/hidden/);
    await expect(page.getByRole('heading', { name: 'Good morning, Librarian' })).toBeVisible();
});

test('book and member registration screens render and remain clearly marked as previews', async ({ page }) => {
    await page.locator('#username').fill('qa-user');
    await page.locator('#password').fill('qa-password');
    await page.getByRole('button', { name: 'Login' }).click();

    await page.getByRole('button', { name: 'Add Book' }).click();
    await expect(page.getByRole('heading', { name: 'Add Book' })).toBeVisible();
    await expect(page.locator('[data-message*="not connected to the desktop database"]')
        .first()).toHaveAttribute('data-message', /not connected to the desktop database/i);

    await page.getByRole('button', { name: 'Add Member' }).click();
    await expect(page.getByRole('heading', { name: 'Add Member' })).toBeVisible();
    await expect(page.locator('[data-message*="not connected to the desktop database"]')
        .first()).toHaveAttribute('data-message', /not connected to the desktop database/i);
});

test('borrowing history and logout remain usable across navigation', async ({ page }) => {
    await page.locator('#username').fill('qa-user');
    await page.locator('#password').fill('qa-password');
    await page.getByRole('button', { name: 'Login' }).click();

    await page.getByRole('button', { name: 'Borrowing History' }).click();
    await expect(page.getByRole('heading', { name: 'Borrowing History' })).toBeVisible();
    await expect(page.getByRole('table')).toBeVisible();

    await page.getByRole('button', { name: 'Logout' }).click();
    await expect(page.locator('#loginPage')).not.toHaveClass(/hidden/);
    await expect(page.locator('#appPage')).toHaveClass(/hidden/);
});
