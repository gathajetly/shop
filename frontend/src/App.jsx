import { useEffect, useState } from 'react';
import { Link, Route, Routes, useNavigate, useParams } from 'react-router-dom';

const money = (n) => `$${Number(n).toFixed(2)}`;

function Home({ add }) {
  const [products, setProducts] = useState(null);
  const [error, setError] = useState('');
  useEffect(() => {
    fetch('/api/products').then((r) => r.json()).then(setProducts).catch(() => setError('Could not load products. Try again.'));
  }, []);
  if (error) return <p role="alert">{error}</p>;
  if (!products) return <p>Loading products…</p>;
  return (
    <section>
      <h1>Everyday things, made slowly</h1>
      <ul className="grid">
        {products.map((p) => (
          <li key={p.id} data-testid="product-card">
            <h2>{p.name}</h2>
            <p>{p.description}</p>
            <p className="price">{money(p.price)}</p>
            <button onClick={() => add(p)}>Add to cart</button>
          </li>
        ))}
      </ul>
    </section>
  );
}

function Cart({ cart, setQty }) {
  const total = cart.reduce((s, i) => s + i.price * i.qty, 0);
  if (!cart.length) return <section><h1>Your cart</h1><p data-testid="empty-cart">Your cart is empty. <Link to="/">Browse products</Link></p></section>;
  return (
    <section>
      <h1>Your cart</h1>
      <ul className="lines">
        {cart.map((i) => (
          <li key={i.id} data-testid="cart-line">
            <span>{i.name}</span>
            <input aria-label={`Quantity for ${i.name}`} type="number" min="0" value={i.qty} onChange={(e) => setQty(i.id, Number(e.target.value))} />
            <span>{money(i.price * i.qty)}</span>
          </li>
        ))}
      </ul>
      <p className="price" data-testid="cart-total">Total {money(total)}</p>
      <Link className="btn" to="/checkout">Go to checkout</Link>
    </section>
  );
}

function Checkout({ cart, clear }) {
  const [email, setEmail] = useState('');
  const [error, setError] = useState('');
  const nav = useNavigate();
  async function submit() {
    setError('');
    const res = await fetch('/api/orders', {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, items: cart.map((i) => ({ productId: i.id, quantity: i.qty })) }),
    });
    if (!res.ok) return setError('We could not place your order. Check your email address and cart.');
    const order = await res.json();
    clear();
    nav(`/order/${order.id}`);
  }
  if (!cart.length) return <section><h1>Checkout</h1><p>Add something to your cart first.</p></section>;
  return (
    <section>
      <h1>Checkout</h1>
      <label>Email<input type="email" value={email} onChange={(e) => setEmail(e.target.value)} /></label>
      {error && <p role="alert">{error}</p>}
      <button onClick={submit}>Place order</button>
    </section>
  );
}

function Confirmation() {
  const { id } = useParams();
  const [order, setOrder] = useState(null);
  useEffect(() => { fetch(`/api/orders/${id}`).then((r) => r.json()).then(setOrder); }, [id]);
  if (!order) return <p>Loading order…</p>;
  return (
    <section>
      <h1 data-testid="order-confirmed">Order #{order.id} confirmed</h1>
      <p>A receipt is on its way to {order.email}. Total {money(order.total)}.</p>
    </section>
  );
}

export default function App() {
  const [cart, setCart] = useState([]);
  const add = (p) => setCart((c) => c.find((i) => i.id === p.id)
    ? c.map((i) => (i.id === p.id ? { ...i, qty: i.qty + 1 } : i))
    : [...c, { id: p.id, name: p.name, price: p.price, qty: 1 }]);
  const setQty = (id, qty) => setCart((c) => c.map((i) => (i.id === id ? { ...i, qty } : i)).filter((i) => i.qty > 0));
  const count = cart.reduce((s, i) => s + i.qty, 0);
  return (
    <>
      <header>
        <Link to="/" className="brand">Kiln &amp; Cord</Link>
        <Link to="/cart" data-testid="cart-link">Cart ({count})</Link>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<Home add={add} />} />
          <Route path="/cart" element={<Cart cart={cart} setQty={setQty} />} />
          <Route path="/checkout" element={<Checkout cart={cart} clear={() => setCart([])} />} />
          <Route path="/order/:id" element={<Confirmation />} />
          <Route path="*" element={<section><h1>Page not found</h1><Link to="/">Back to the shop</Link></section>} />
        </Routes>
      </main>
    </>
  );
}
