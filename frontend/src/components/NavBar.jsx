import { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { notifications } from '../services/api';

export default function NavBar() {
  const nav = useNavigate();
  const loc = useLocation();
  const [unread, setUnread] = useState(0);
  const name = localStorage.getItem('fullName');
  const role = localStorage.getItem('role');
  const isStudent = role === 'STUDENT';
  const isRecruiter = role === 'RECRUITER' || role === 'ADMIN';

  useEffect(() => {
    if (!name) {
      setUnread(0);
      return;
    }
    const load = () => {
      notifications.unreadCount().then(d => setUnread(d.count)).catch(() => {});
    };
    load();
    const timer = setInterval(load, 15000);
    window.addEventListener('notifications-updated', load);
    return () => {
      clearInterval(timer);
      window.removeEventListener('notifications-updated', load);
    };
  }, [name, loc.pathname]);

  const logout = () => {
    localStorage.clear();
    nav('/login');
  };

  return (
    <div className="nav">
      <Link to="/" className="brand">
        <img src="/avatar.svg" alt="Campus 2 Corporate" />
        <span>PlaceMe</span>
      </Link>
      <div>
        <Link to="/jobs">Jobs</Link>
        {isStudent && <Link to="/applications">My Applications</Link>}
        {isRecruiter && <Link to="/post-job">Post a Job</Link>}
        {name && (
          <Link to="/notifications">
            Notifications{unread > 0 ? ` (${unread})` : ''}
          </Link>
        )}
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
