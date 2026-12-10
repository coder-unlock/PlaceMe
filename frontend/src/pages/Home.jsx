import { Link } from 'react-router-dom';

export default function Home() {
  return (
    <div className="container">
      <div className="card" style={{ textAlign: 'center', padding: 40 }}>
        <img src="/seal.svg" alt="" height="80" />
        <h1>PlaceMe</h1>
        <p className="muted">Campus 2 Corporate · Training Placement Portal</p>
        <p>Browse open roles, apply with a click, and track your journey from campus to corporate.</p>
        <Link to="/jobs" className="btn" style={{ display: 'inline-block', marginTop: 10 }}>
          View jobs
        </Link>
      </div>
    </div>
  );
}
