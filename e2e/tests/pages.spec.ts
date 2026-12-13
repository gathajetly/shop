import { test, expect } from '@playwright/test';

test('home page lists products', async ({ page }) => {
  await page.goto('/');
  await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
  await expect(page.getByTestId('product-card')).toHaveCount(4);
});

test('cart page is empty at first', async ({ page }) => {
  await page.goto('/cart');
  await expect(page.getByTestId('empty-cart')).toBeVisible();
});

test('unknown route shows not-found page', async ({ page }) => {
  await page.goto('/nope');
  await expect(page.getByRole('heading', { name: 'Page not found' })).toBeVisible();
});

test('adding to cart updates count and total', async ({ page }) => {
  await page.goto('/');
  await page.getByRole('button', { name: 'Add to cart' }).first().click();
  await expect(page.getByTestId('cart-link')).toContainText('(1)');
  await page.getByTestId('cart-link').click();
  await expect(page.getByTestId('cart-line')).toHaveCount(1);
  await expect(page.getByTestId('cart-total')).toContainText('$');
});

test('full purchase flow: browse, cart, checkout, confirmation', async ({ page }) => {
  await page.goto('/');
  await page.getByRole('button', { name: 'Add to cart' }).first().click();
  await page.getByTestId('cart-link').click();
  await page.getByRole('link', { name: 'Go to checkout' }).click();
  await page.getByLabel('Email').fill('buyer@example.com');
  await page.getByRole('button', { name: 'Place order' }).click();
  await expect(page.getByTestId('order-confirmed')).toContainText('confirmed');
});

test('checkout rejects an invalid email', async ({ page }) => {
  await page.goto('/');
  await page.getByRole('button', { name: 'Add to cart' }).first().click();
  await page.getByTestId('cart-link').click();
  await page.getByRole('link', { name: 'Go to checkout' }).click();
  await page.getByLabel('Email').fill('not-an-email');
  await page.getByRole('button', { name: 'Place order' }).click();
  await expect(page.getByRole('alert')).toBeVisible();
});
