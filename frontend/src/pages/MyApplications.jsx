import { useEffect, useState } from 'react';
import { applications } from '../services/api';

export default function MyApplications() {
  const [list, setList] = useState([]);
  useEffect(() => { applications.mine().then(setList); }, []);
  return (
    <div className="container">
      <h2>My applications</h2>
      {list.length === 0 && <p className="muted">You haven't applied anywhere yet.</p>}
      {list.map(a => (
        <div className="card" key={a.id}>
          <h3>{a.job?.title} · {a.job?.company}</h3>
          <p>Status: <span className="badge">{a.status}</span></p>
          <p className="muted">Applied: {new Date(a.appliedAt).toLocaleString()}</p>
        </div>
      ))}
    </div>
  );
}
