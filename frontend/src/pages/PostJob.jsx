import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { jobs } from '../services/api';

export default function PostJob() {
  const [form, setForm] = useState({
    title: '', company: '', description: '',
    skills: '', minCgpa: '', ctcLakhs: ''
  });
  const [err, setErr] = useState(null);
  const [busy, setBusy] = useState(false);
  const nav = useNavigate();

  const change = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setErr(null); setBusy(true);
    try {
      await jobs.create({
        ...form,
        minCgpa: form.minCgpa ? Number(form.minCgpa) : null,
        ctcLakhs: form.ctcLakhs ? Number(form.ctcLakhs) : null,
      });
      nav('/jobs');
    } catch (e) {
      setErr(e.response?.data?.error || 'Could not post job');
    } finally {
      setBusy(false);
    }
  };

  return (
    <form className="form card" onSubmit={submit}>
      <h2>Post a new job</h2>
      <input value={form.title} onChange={change('title')} placeholder="Job title" required />
      <input value={form.company} onChange={change('company')} placeholder="Company" required />
      <input value={form.description} onChange={change('description')} placeholder="Short description" />
      <input value={form.skills} onChange={change('skills')} placeholder="Skills (comma separated)" />
      <input value={form.minCgpa} onChange={change('minCgpa')} type="number" step="0.1" placeholder="Min CGPA" />
      <input value={form.ctcLakhs} onChange={change('ctcLakhs')} type="number" placeholder="CTC (lakhs)" />
      {err && <p style={{ color: 'crimson' }}>{err}</p>}
      <button type="submit" disabled={busy}>{busy ? 'Posting…' : 'Post job'}</button>
    </form>
  );
}
