import { useEffect, useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { auth } from '../services/api';

export default function Login({ collegeMode = false }) {
  const [isCollege, setIsCollege] = useState(collegeMode);
  const [email, setEmail] = useState(collegeMode ? 'college@c2c.io' : 'priya@c2c.io');
  const [password, setPassword] = useState('pass1234');
  const [err, setErr] = useState(null);
  const nav = useNavigate();

  useEffect(() => {
    setIsCollege(collegeMode);
    setEmail(collegeMode ? 'college@c2c.io' : 'priya@c2c.io');
    setErr(null);
  }, [collegeMode]);

  const toggleMode = () => {
    const next = !isCollege;
    setIsCollege(next);
    setEmail(next ? 'college@c2c.io' : 'priya@c2c.io');
    setErr(null);
  };

  const submit = async (e) => {
    e.preventDefault();
    setErr(null);
    try {
      const r = await (isCollege ? auth.collegeLogin({ email, password }) : auth.login({ email, password }));
      localStorage.setItem('token', r.token);
      localStorage.setItem('fullName', r.fullName);
      localStorage.setItem('role', r.role);
      nav('/dashboard');
    } catch (e) {
      setErr(e.response?.data?.error || 'Login failed');
    }
  };

  return (
    <form className="form card" onSubmit={submit}>
      <div style={{ textAlign: 'center', marginBottom: 20 }}>
        <img src="/seal.svg" alt="Campus 2 Corporate" height="110" />
        <h2 style={{ margin: '14px 0 0' }}>{isCollege ? 'College login' : 'Welcome back'}</h2>
      </div>
      <input value={email} onChange={e => setEmail(e.target.value)} placeholder="Email" />
      <input value={password} onChange={e => setPassword(e.target.value)} type="password" placeholder="Password" />
      {err && <p style={{ color: 'crimson' }}>{err}</p>}
      <button type="submit">{isCollege ? 'Login as College' : 'Login'}</button>
      <p className="muted" style={{ marginTop: 10 }}>
        <button type="button" onClick={toggleMode} style={{ padding: '4px 10px', fontSize: '0.82rem' }}>
          {isCollege ? 'Switch to User login' : 'College login'}
        </button>
        {!isCollege && <> · New here? <Link to="/signup">Create an account</Link></>}
      </p>
    </form>
  );
}
