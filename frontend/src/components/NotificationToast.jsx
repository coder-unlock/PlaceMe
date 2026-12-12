import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useNotifications } from '../context/NotificationContext.jsx';

function ToastItem({ toast, onDismiss, onView }) {
  const [paused, setPaused] = useState(false);

  useEffect(() => {
    if (paused) return;
    const timer = window.setTimeout(() => onDismiss(toast.id), 9000);
    return () => window.clearTimeout(timer);
  }, [paused, toast.id, onDismiss]);

  return (
    <div
      className="notif-toast"
      onMouseEnter={() => setPaused(true)}
      onMouseLeave={() => setPaused(false)}
      onFocus={() => setPaused(true)}
      onBlur={(e) => {
        if (!e.currentTarget.contains(e.relatedTarget)) {
          setPaused(false);
        }
      }}
    >
      <div className="notif-toast-body">
        <span className="notif-toast-kicker">New job alert</span>
        <strong className="notif-toast-title">{toast.title}</strong>
        <span className="notif-toast-msg">{toast.message}</span>
        <div className="notif-toast-actions">
          <button
            type="button"
            className="notif-toast-view"
            onClick={() => onView(toast)}
          >
            View job
          </button>
          <button
            type="button"
            className="notif-toast-close"
            aria-label={`Dismiss notification: ${toast.title}`}
            onClick={() => onDismiss(toast.id)}
          >
            Dismiss
          </button>
        </div>
      </div>
    </div>
  );
}

export default function NotificationToast() {
  const ctx = useNotifications();
  const nav = useNavigate();
  const regionRef = useRef(null);

  const supportsPopover =
    typeof HTMLElement !== 'undefined' &&
    Object.hasOwn(HTMLElement.prototype, 'popover');

  const toasts = ctx?.toasts || [];
  const announcement = ctx?.announcement || '';

  useEffect(() => {
    const el = regionRef.current;
    if (!el || !supportsPopover) return;
    el.setAttribute('popover', 'manual');

    if (toasts.length > 0) {
      if (!el.matches(':popover-open')) {
        try {
          el.showPopover();
        } catch {
          // Ignore if element is not yet connected
        }
      }
    } else if (el.matches(':popover-open')) {
      try {
        el.hidePopover();
      } catch {
        // Ignore
      }
    }
  }, [toasts.length, supportsPopover]);

  if (!ctx || !ctx.isStudent) return null;

  const { markRead, dismissToast } = ctx;

  const handleView = async (toast) => {
    if (!toast.read) {
      await markRead(toast.id);
    }
    dismissToast(toast.id);
    nav(toast.jobId ? `/jobs?highlight=${toast.jobId}` : '/jobs');
  };

  return (
    <>
      <p className="visually-hidden">Job notification announcements</p>
      <div className="visually-hidden" aria-live="polite" aria-atomic="true">
        {announcement}
      </div>

      <div
        ref={regionRef}
        role="region"
        aria-label="Notifications"
        className={`notif-toast-region${toasts.length > 0 ? ' has-toasts' : ''}`}
      >
        {toasts.map(toast => (
          <ToastItem
            key={toast.id}
            toast={toast}
            onDismiss={dismissToast}
            onView={handleView}
          />
        ))}
      </div>
    </>
  );
}
