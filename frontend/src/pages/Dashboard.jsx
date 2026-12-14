import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { dashboard } from '../services/api';

export default function Dashboard() {
  const [me, setMe] = useState(null);
  const [err, setErr] = useState(null);

  useEffect(() => {
    dashboard.me()
      .then(setMe)
      .catch(e => setErr(e.response?.data?.error || 'Please login to view your dashboard'));
  }, []);

  if (err) {
    return (
      <div className="container">
        <div className="card">
          <p style={{ color: 'crimson' }}>{err}</p>
          <Link to="/login" className="btn">Login</Link>
        </div>
      </div>
    );
  }

  if (!me) return <div className="container"><p className="muted">Loading...</p></div>;

  const title = `${me.role.charAt(0) + me.role.slice(1).toLowerCase()} Dashboard`;

  return (
    <div className="container">
      <h2>{title}</h2>
      <div className="card">
        <h3>{me.name} <span className="badge">{me.role}</span></h3>
        <p><strong>ID:</strong> {me.id}</p>
        <p><strong>Email:</strong> {me.email}</p>
        {me.collegeName && <p><strong>College:</strong> {me.collegeName}</p>}
      </div>
    </div>
  );
}
