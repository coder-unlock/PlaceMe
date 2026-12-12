import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { auth, notifyAuthChanged } from '../services/api';

export default function Signup() {
  const [form, setForm] = useState({ fullName: '', email: '', password: '', role: 'STUDENT' });
  const [err, setErr] = useState(null);
  const nav = useNavigate();

  const change = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    try {
      const r = await auth.signup(form);
      localStorage.setItem('token', r.token);
      localStorage.setItem('fullName', r.fullName);
      localStorage.setItem('role', r.role);
      notifyAuthChanged();
      nav('/jobs');
    } catch (e) {
      setErr(e.response?.data?.error || 'Signup failed');
    }
  };

  return (
    <form className="form card" onSubmit={submit}>
      <div style={{ textAlign: 'center', marginBottom: 20 }}>
        <img src="/seal.svg" alt="Campus 2 Corporate" height="110" />
        <h2 style={{ margin: '14px 0 0' }}>Join PlaceMe</h2>
      </div>
      <input value={form.fullName} onChange={change('fullName')} placeholder="Full name" />
      <input value={form.email} onChange={change('email')} placeholder="Email" />
      <input value={form.password} onChange={change('password')} type="password" placeholder="Password" />
      <select value={form.role} onChange={change('role')}>
        <option value="STUDENT">Student</option>
        <option value="RECRUITER">Recruiter</option>
        <option value="MENTOR">Mentor</option>
      </select>
      {err && <p style={{ color: 'crimson' }}>{err}</p>}
      <button type="submit">Create account</button>
    </form>
  );
}
