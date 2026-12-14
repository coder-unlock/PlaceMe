import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { jobs as jobsApi, applications, college as collegeApi } from '../services/api';

export default function Jobs() {
  const [list, setList] = useState([]);
  const [overview, setOverview] = useState(null);
  const [filter, setFilter] = useState('');
  const [msg, setMsg] = useState(null);
  const token = localStorage.getItem('token');
  const role = localStorage.getItem('role');

  useEffect(() => {
    jobsApi.list().then(setList);
    if (token && role === 'COLLEGE') {
      collegeApi.overview().then(setOverview).catch(() => {});
    }
  }, [token, role]);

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
      {overview && (
        <>
          <div className="card">
            <h3>Students ({overview.collegeName})</h3>
            {overview.students.length === 0 && <p className="muted">No students found.</p>}
            {overview.students.map(s => (
              <p key={s.id} style={{ margin: '6px 0' }}>
                <strong>{s.fullName}</strong> <span className="muted">· {s.email}</span>{' '}
                <span className="badge">{s.placed ? `Placed · ${s.companies.join(', ')}` : 'Not Placed'}</span>
              </p>
            ))}
          </div>
          <div className="card">
            <h3>Companies</h3>
            {overview.companies.map(c => (
              <span className="badge" key={c.company}>
                {c.company} ({c.openRoles} {c.openRoles === 1 ? 'role' : 'roles'}{c.maxCtcLakhs ? ` · ₹${c.maxCtcLakhs}L` : ''})
              </span>
            ))}
          </div>
        </>
      )}
      <h2>Open positions</h2>
      <input placeholder="Search by title, company, skill…"
             value={filter} onChange={e => setFilter(e.target.value)} />
      {msg && <p>{msg}</p>}
      {visible.map(j => (
        <div className="card" key={j.id}>
          <h3>{j.title} <span className="muted">· {j.company}</span></h3>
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
      ))}
    </div>
  );
}
