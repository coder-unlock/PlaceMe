import { useEffect, useRef, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { jobs as jobsApi, applications } from '../services/api';
import { useNotifications } from '../context/NotificationContext.jsx';

export default function Jobs() {
  const [list, setList] = useState([]);
  const [filter, setFilter] = useState('');
  const [msg, setMsg] = useState(null);
  const [searchParams] = useSearchParams();
  const highlightId = Number(searchParams.get('highlight')) || null;
  const cardRefs = useRef(new Map());
  const notifCtx = useNotifications();
  const latestJobVersion = notifCtx?.latestJobVersion ?? 0;

  const token = localStorage.getItem('token');
  const role = localStorage.getItem('role');

  useEffect(() => {
    jobsApi.list().then(setList);
  }, [latestJobVersion]);

  useEffect(() => {
    if (!highlightId || list.length === 0) return;
    const el = cardRefs.current.get(highlightId);
    if (el) {
      el.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }
  }, [highlightId, list]);

  const apply = async (id) => {
    try {
      await applications.apply(id);
      setMsg('Applied!');
    } catch (e) {
      setMsg(e.response?.data?.error || 'Could not apply');
    }
  };

  const visible = list.filter(j =>
    (j.title + j.company + (j.skills || '')).toLowerCase().includes(filter.toLowerCase()));

  return (
    <div className="container">
      <h2>Open positions</h2>
      <input placeholder="Search by title, company, skill…"
             value={filter} onChange={e => setFilter(e.target.value)} />
      {msg && <p>{msg}</p>}
      {visible.map(j => {
        const isHighlighted = highlightId === j.id;
        return (
          <div
            className={`card${isHighlighted ? ' card-highlight' : ''}`}
            key={j.id}
            ref={(el) => {
              if (el) cardRefs.current.set(j.id, el);
              else cardRefs.current.delete(j.id);
            }}
          >
            <h3>
              {j.title} <span className="muted">· {j.company}</span>
              {isHighlighted && (
                <span className="badge" style={{ marginLeft: 8 }}>New</span>
              )}
            </h3>
            <p>{j.description}</p>
            <p>
              {(j.skills || '').split(',').filter(Boolean).map(s =>
                <span className="badge" key={s}>{s.trim()}</span>)}
            </p>
            <p className="muted">
              Min CGPA: {j.minCgpa ?? '-'} · CTC: ₹{j.ctcLakhs ?? '-'}L
            </p>
            {token && role === 'STUDENT' && (
              <button onClick={() => apply(j.id)}>Apply</button>
            )}
            {token && (role === 'RECRUITER' || role === 'ADMIN') && (
              <Link to={`/jobs/${j.id}/applicants`} className="btn"
                    style={{ display: 'inline-block' }}>
                View applicants
              </Link>
            )}
          </div>
        );
      })}
    </div>
  );
}
