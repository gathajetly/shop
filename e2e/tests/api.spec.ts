import { test, expect } from '@playwright/test';

test.describe('API', () => {
  test('GET /api/products returns the catalogue', async ({ request }) => {
    const res = await request.get('/api/products');
    expect(res.ok()).toBeTruthy();
    const body = await res.json();
    expect(body.length).toBeGreaterThanOrEqual(4);
    expect(body[0]).toMatchObject({ id: expect.any(Number), name: expect.any(String), price: expect.anything() });
  });

  test('GET unknown product returns 404', async ({ request }) => {
    expect((await request.get('/api/products/999999')).status()).toBe(404);
  });

  test('POST /api/orders creates an order that can be fetched', async ({ request }) => {
    const [first] = await (await request.get('/api/products')).json();
    const created = await request.post('/api/orders', { data: { email: 'api@example.com', items: [{ productId: first.id, quantity: 1 }] } });
    expect(created.status()).toBe(201);
    const order = await created.json();
    const fetched = await request.get(`/api/orders/${order.id}`);
    expect((await fetched.json()).email).toBe('api@example.com');
  });

  test('POST /api/orders validates input', async ({ request }) => {
    const res = await request.post('/api/orders', { data: { email: 'bad', items: [] } });
    expect(res.status()).toBe(400);
  });
});
