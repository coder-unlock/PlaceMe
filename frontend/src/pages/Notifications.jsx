import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { notifications as notificationsApi } from '../services/api';

export default function Notifications() {
  const [list, setList] = useState([]);

  const load = () => {
    notificationsApi.list().then(setList).catch(() => {});
  };

  useEffect(load, []);

  const markRead = async (id) => {
    await notificationsApi.markRead(id);
    setList(prev => prev.map(n => n.id === id ? { ...n, read: true } : n));
    window.dispatchEvent(new Event('notifications-updated'));
  };

  const markAllRead = async () => {
    await notificationsApi.markAllRead();
    setList(prev => prev.map(n => ({ ...n, read: true })));
    window.dispatchEvent(new Event('notifications-updated'));
  };

  const hasUnread = list.some(n => !n.read);

  return (
    <div className="container">
      <div className="row" style={{ justifyContent: 'space-between', marginBottom: 16 }}>
        <h2 style={{ marginBottom: 0 }}>Notifications</h2>
        {hasUnread && <button onClick={markAllRead}>Mark all read</button>}
      </div>
      {list.length === 0 && <p className="muted">No notifications yet.</p>}
      {list.map(n => (
        <div className="card" key={n.id}>
          <div className="row" style={{ justifyContent: 'space-between' }}>
            <div>
              {!n.read && <span className="badge">New</span>}
              <span>{n.message}</span>
            </div>
            <div className="row">
              {n.link && <Link to={n.link} className="btn">View</Link>}
              {!n.read && <button onClick={() => markRead(n.id)}>Mark read</button>}
            </div>
          </div>
          <p className="muted" style={{ marginBottom: 0, marginTop: 8 }}>
            {new Date(n.createdAt).toLocaleString()}
          </p>
        </div>
      ))}
    </div>
  );
}
