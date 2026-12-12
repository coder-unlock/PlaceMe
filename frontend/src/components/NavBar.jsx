import { Link, useLocation, useNavigate } from 'react-router-dom';
import { notifyAuthChanged } from '../services/api';
import NotificationBell from './NotificationBell.jsx';

export default function NavBar() {
  const nav = useNavigate();
  useLocation();
  const name = localStorage.getItem('fullName');
  const role = localStorage.getItem('role');
  const isStudent = role === 'STUDENT';
  const isRecruiter = role === 'RECRUITER' || role === 'ADMIN';

  const logout = () => {
    localStorage.clear();
    notifyAuthChanged();
    nav('/login');
  };

  return (
    <div className="nav">
      <Link to="/" className="brand">
        <img src="/avatar.svg" alt="Campus 2 Corporate" />
        <span>PlaceMe</span>
      </Link>
      <div className="nav-actions">
        <Link to="/jobs">Jobs</Link>
        {isStudent && <Link to="/applications">My Applications</Link>}
        {isRecruiter && <Link to="/post-job">Post a Job</Link>}
        {isStudent && <NotificationBell />}
        {name ? (
          <button onClick={logout} style={{ marginLeft: 16 }}>
            Logout ({name} · {role})
          </button>
        ) : (
          <>
            <Link to="/login">Login</Link>
            <Link to="/signup">Sign up</Link>
          </>
        )}
      </div>
    </div>
  );
}
