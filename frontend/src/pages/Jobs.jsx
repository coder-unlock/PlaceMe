import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { jobs as jobsApi, applications } from '../services/api';

export default function Jobs() {
  const [list, setList] = useState([]);
  const [filter, setFilter] = useState('');
  const [msg, setMsg] = useState(null);
  const token = localStorage.getItem('token');
  const role = localStorage.getItem('role');

  useEffect(() => { jobsApi.list().then(setList); }, []);

  const apply = async (id) => {
    try {
      await applications.apply(id);
      setMsg('Applied!');
    } catch (e) {
      setMsg(e.response?.data?.error || 'Could not apply');
    }
  };

  const toggleStatus = async (job) => {
    const nextStatus = job.status === 'CLOSED' ? 'OPEN' : 'CLOSED';
    try {
      const updated = await jobsApi.updateStatus(job.id, nextStatus);
      setList(prev => prev.map(j => (j.id === updated.id ? updated : j)));
      setMsg(`Job "${updated.title}" marked ${updated.status}.`);
    } catch (e) {
      setMsg(e.response?.data?.error || 'Could not update job status');
    }
  };

  const formatDeadline = (iso) => {
    if (!iso) return 'No deadline';
    return new Date(iso).toLocaleString();
  };

  const getStatusLabel = (j) => {
    if (j.status === 'CLOSED') return 'CLOSED';
    if (j.deadline && new Date(j.deadline).getTime() < Date.now()) return 'EXPIRED';
    return 'OPEN';
  };

  const statusStyle = (label) => {
    if (label === 'OPEN') return { background: '#dcfce7', color: '#166534' };
    return { background: '#fee2e2', color: '#991b1b' };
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
        const label = getStatusLabel(j);
        const canApply = label === 'OPEN';
        return (
          <div className="card" key={j.id}>
            <h3>
              {j.title} <span className="muted">· {j.company}</span>{' '}
              <span className="badge" style={statusStyle(label)}>{label}</span>
            </h3>
            <p>{j.description}</p>
            <p>
              {(j.skills || '').split(',').filter(Boolean).map(s =>
                <span className="badge" key={s}>{s.trim()}</span>)}
            </p>
            <p className="muted">
              Min CGPA: {j.minCgpa ?? '-'} · CTC: ₹{j.ctcLakhs ?? '-'}L · Deadline: {formatDeadline(j.deadline)}
            </p>
            {token && role === 'STUDENT' && (
              <button onClick={() => apply(j.id)} disabled={!canApply}>
                {canApply ? 'Apply' : label === 'CLOSED' ? 'Closed' : 'Deadline passed'}
              </button>
            )}
            {token && (role === 'RECRUITER' || role === 'ADMIN') && (
              <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
                <Link to={`/jobs/${j.id}/applicants`} className="btn"
                      style={{ display: 'inline-block' }}>
                  View applicants
                </Link>
                <button type="button" onClick={() => toggleStatus(j)}>
                  {j.status === 'CLOSED' ? 'Reopen job' : 'Close job'}
                </button>
              </div>
            )}
          </div>
        );
      })}
    </div>
  );
}
