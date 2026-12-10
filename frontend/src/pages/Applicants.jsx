import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import { jobs as jobsApi, applications } from '../services/api';

export default function Applicants() {
  const { jobId } = useParams();
  const [job, setJob] = useState(null);
  const [list, setList] = useState([]);
  const [err, setErr] = useState(null);

  useEffect(() => {
    jobsApi.get(jobId).then(setJob).catch(() => {});
    applications.forJob(jobId)
      .then(setList)
      .catch(e => setErr(e.response?.data?.error || 'Could not load applicants'));
  }, [jobId]);

  return (
    <div className="container">
      <p><Link to="/jobs">← Back to jobs</Link></p>
      <h2>Applicants {job && <>· {job.title} <span className="muted">· {job.company}</span></>}</h2>
      {err && <p style={{ color: 'crimson' }}>{err}</p>}
      {!err && list.length === 0 && <p className="muted">No one has applied yet.</p>}
      {list.map(a => (
        <div className="card" key={a.id}>
          <h3>{a.student?.fullName} <span className="muted">· {a.student?.email}</span></h3>
          <p>
            <span className="badge">{a.status}</span>
            <span className="muted" style={{ marginLeft: 8 }}>
              Applied: {new Date(a.appliedAt).toLocaleString()}
            </span>
          </p>
        </div>
      ))}
    </div>
  );
}
