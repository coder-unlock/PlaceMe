import { useEffect, useId, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useNotifications } from '../context/NotificationContext.jsx';

function formatRelativeTime(iso) {
  if (!iso) return '';
  const diffSec = Math.max(0, Math.floor((Date.now() - new Date(iso).getTime()) / 1000));
  if (diffSec < 60) return 'Just now';
  const mins = Math.floor(diffSec / 60);
  if (mins < 60) return `${mins}m ago`;
  const hrs = Math.floor(mins / 60);
  if (hrs < 24) return `${hrs}h ago`;
  const days = Math.floor(hrs / 24);
  if (days < 7) return `${days}d ago`;
  return new Date(iso).toLocaleDateString();
}

export default function NotificationBell() {
  const ctx = useNotifications();
  const nav = useNavigate();
  const rawId = useId();
  const panelId = `notif-panel-${rawId.replace(/:/g, '')}`;

  const triggerRef = useRef(null);
  const panelRef = useRef(null);
  const [open, setOpen] = useState(false);

  const supportsPopover =
    typeof HTMLElement !== 'undefined' &&
    Object.hasOwn(HTMLElement.prototype, 'popover');

  useEffect(() => {
    const trigger = triggerRef.current;
    const panel = panelRef.current;
    if (!trigger || !panel || !supportsPopover) return;

    panel.setAttribute('popover', 'auto');
    trigger.setAttribute('popovertarget', panelId);

    const positionFallback = () => {
      if (CSS.supports('position-area', 'block-end')) return;
      const rect = trigger.getBoundingClientRect();
      const panelWidth = Math.min(380, window.innerWidth - 24);
      const left = Math.max(12, Math.min(rect.right - panelWidth, window.innerWidth - panelWidth - 12));
      const top = rect.bottom + 10;
      panel.style.position = 'fixed';
      panel.style.inset = 'auto';
      panel.style.margin = '0';
      panel.style.top = `${top}px`;
      panel.style.left = `${left}px`;
    };

    const onBeforeToggle = (e) => {
      if (e.newState === 'open') {
        positionFallback();
      }
    };

    const onToggle = (e) => {
      setOpen(e.newState === 'open');
    };

    panel.addEventListener('beforetoggle', onBeforeToggle);
    panel.addEventListener('toggle', onToggle);
    return () => {
      panel.removeEventListener('beforetoggle', onBeforeToggle);
      panel.removeEventListener('toggle', onToggle);
    };
  }, [panelId, supportsPopover]);

  // Non-popover browser fallback: Esc + outside click
  useEffect(() => {
    if (supportsPopover || !open) return;
    const onKeyDown = (e) => {
      if (e.key === 'Escape') {
        setOpen(false);
        triggerRef.current?.focus();
      }
    };
    const onPointerDown = (e) => {
      if (
        panelRef.current &&
        !panelRef.current.contains(e.target) &&
        triggerRef.current &&
        !triggerRef.current.contains(e.target)
      ) {
        setOpen(false);
      }
    };
    document.addEventListener('keydown', onKeyDown);
    document.addEventListener('pointerdown', onPointerDown);
    return () => {
      document.removeEventListener('keydown', onKeyDown);
      document.removeEventListener('pointerdown', onPointerDown);
    };
  }, [open, supportsPopover]);

  if (!ctx || !ctx.isStudent) return null;

  const { items, unreadCount, loading, markRead, markAllRead } = ctx;

  const closePanel = () => {
    if (supportsPopover && panelRef.current?.matches(':popover-open')) {
      panelRef.current.hidePopover();
    } else {
      setOpen(false);
    }
  };

  const handleOpenNotification = async (item) => {
    if (!item.read) {
      await markRead(item.id);
    }
    closePanel();
    if (item.jobId) {
      nav(`/jobs?highlight=${item.jobId}`);
    } else {
      nav('/jobs');
    }
  };

  const label = unreadCount > 0
    ? `Notifications, ${unreadCount} unread`
    : 'Notifications';

  return (
    <span className="notif-wrap">
      <button
        ref={triggerRef}
        type="button"
        className="notif-bell-btn"
        aria-label={label}
        aria-expanded={open}
        aria-controls={panelId}
        onClick={!supportsPopover ? () => setOpen(o => !o) : undefined}
      >
        <svg
          aria-hidden="true"
          width="20"
          height="20"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
          strokeLinecap="round"
          strokeLinejoin="round"
        >
          <path d="M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9" />
          <path d="M13.73 21a2 2 0 0 1-3.46 0" />
        </svg>
        {unreadCount > 0 && (
          <span className="notif-badge" aria-hidden="true">
            {unreadCount > 99 ? '99+' : unreadCount}
          </span>
        )}
      </button>

      <div
        ref={panelRef}
        id={panelId}
        className={`notif-popover${!supportsPopover && open ? ' is-open' : ''}`}
      >
        <div className="notif-popover-header">
          <div className="notif-popover-title-group">
            <h3>Notifications</h3>
            {unreadCount > 0 && (
              <span className="notif-count-pill">{unreadCount} new</span>
            )}
          </div>
          {unreadCount > 0 && (
            <button
              type="button"
              className="notif-mark-all"
              onClick={markAllRead}
            >
              Mark all read
            </button>
          )}
        </div>

        <div className="notif-popover-body">
          {loading && items.length === 0 ? (
            <p className="muted notif-empty">Loading notifications…</p>
          ) : items.length === 0 ? (
            <p className="muted notif-empty">
              No job alerts yet. When a recruiter posts a new job, you will see it here.
            </p>
          ) : (
            <ul className="notif-list">
              {items.map(item => (
                <li key={item.id} className={`notif-item${item.read ? '' : ' is-unread'}`}>
                  <button
                    type="button"
                    className="notif-item-btn"
                    onClick={() => handleOpenNotification(item)}
                  >
                    <span className="notif-dot" aria-hidden="true" />
                    <span className="notif-item-content">
                      <span className="notif-item-title">
                        {item.title}
                        {!item.read && <span className="visually-hidden"> (unread)</span>}
                      </span>
                      <span className="notif-item-msg">{item.message}</span>
                      <span className="notif-item-time">{formatRelativeTime(item.createdAt)}</span>
                    </span>
                  </button>
                </li>
              ))}
            </ul>
          )}
        </div>
      </div>
    </span>
  );
}
