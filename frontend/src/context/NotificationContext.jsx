import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { notifications as notificationsApi } from '../services/api';

const NotificationContext = createContext(null);

const TOASTED_IDS_KEY = 'placeme_toasted_notif_ids';

function readToastedIds() {
  try {
    const raw = localStorage.getItem(TOASTED_IDS_KEY);
    return new Set(raw ? JSON.parse(raw) : []);
  } catch {
    return new Set();
  }
}

function saveToastedIds(set) {
  try {
    const recent = Array.from(set).slice(-100);
    localStorage.setItem(TOASTED_IDS_KEY, JSON.stringify(recent));
  } catch {
    // ignore storage quota errors
  }
}

function readAuthState() {
  return {
    token: localStorage.getItem('token'),
    role: localStorage.getItem('role'),
    fullName: localStorage.getItem('fullName'),
  };
}

export function NotificationProvider({ children }) {
  const [auth, setAuth] = useState(readAuthState);
  const [items, setItems] = useState([]);
  const [toasts, setToasts] = useState([]);
  const [announcement, setAnnouncement] = useState('');
  const [loading, setLoading] = useState(false);
  const [latestJobVersion, setLatestJobVersion] = useState(0);

  const knownIdsRef = useRef(new Set());
  const initializedRef = useRef(false);

  const isStudent = Boolean(auth.token && auth.role === 'STUDENT');

  useEffect(() => {
    const syncAuth = () => setAuth(readAuthState());
    window.addEventListener('placeme-auth-changed', syncAuth);
    window.addEventListener('storage', syncAuth);
    return () => {
      window.removeEventListener('placeme-auth-changed', syncAuth);
      window.removeEventListener('storage', syncAuth);
    };
  }, []);

  const announce = useCallback((text) => {
    if (!text) return;
    if (typeof document !== 'undefined' && typeof document.ariaNotify === 'function') {
      try {
        document.ariaNotify(text);
        return;
      } catch {
        // fall through to live region
      }
    }
    setAnnouncement('');
    requestAnimationFrame(() => setAnnouncement(text));
  }, []);

  const pushIncoming = useCallback((incoming, { showToast = true } = {}) => {
    if (!incoming || !incoming.id) return;
    const isNew = !knownIdsRef.current.has(incoming.id);
    knownIdsRef.current.add(incoming.id);

    setItems(prev => {
      const idx = prev.findIndex(item => item.id === incoming.id);
      if (idx >= 0) {
        const next = [...prev];
        next[idx] = incoming;
        return next;
      }
      return [incoming, ...prev].slice(0, 50);
    });

    if (isNew && showToast) {
      const toasted = readToastedIds();
      toasted.add(incoming.id);
      saveToastedIds(toasted);

      setLatestJobVersion(v => v + 1);
      setToasts(prev => {
        if (prev.some(t => t.id === incoming.id)) return prev;
        return [incoming, ...prev].slice(0, 3);
      });
      announce(`${incoming.title}. ${incoming.message}. Actions available.`);
    }
  }, [announce]);

  const refresh = useCallback(async () => {
    if (!isStudent) return;
    try {
      const list = await notificationsApi.list();
      const wasInitialized = initializedRef.current;

      if (!wasInitialized) {
        knownIdsRef.current = new Set(list.map(n => n.id));
        initializedRef.current = true;
        setItems(list);

        // Surface unseen unread notifications on login (without repeating across page reloads)
        const toasted = readToastedIds();
        const unseenUnread = list.filter(n => !n.read && !toasted.has(n.id));
        list.forEach(n => toasted.add(n.id));
        saveToastedIds(toasted);

        if (unseenUnread.length > 0) {
          const toShow = unseenUnread.slice(0, 2);
          setToasts(prev => {
            const filtered = toShow.filter(n => !prev.some(t => t.id === n.id));
            return [...filtered, ...prev].slice(0, 3);
          });
          const newest = toShow[0];
          announce(`${newest.title}. ${newest.message}. Actions available.`);
        }
        return;
      }

      const newlyDiscovered = list.filter(n => !knownIdsRef.current.has(n.id));
      list.forEach(n => knownIdsRef.current.add(n.id));
      setItems(list);

      if (newlyDiscovered.length > 0) {
        const toasted = readToastedIds();
        newlyDiscovered.forEach(n => toasted.add(n.id));
        saveToastedIds(toasted);

        setLatestJobVersion(v => v + 1);
        const newest = newlyDiscovered[0];
        setToasts(prev => {
          const filtered = newlyDiscovered.filter(n => !prev.some(t => t.id === n.id));
          return [...filtered, ...prev].slice(0, 3);
        });
        announce(`${newest.title}. ${newest.message}. Actions available.`);
      }
    } catch {
      // Ignore transient network errors; SSE / next poll will retry
    }
  }, [isStudent, announce]);

  useEffect(() => {
    if (!isStudent) {
      knownIdsRef.current = new Set();
      initializedRef.current = false;
      setItems([]);
      setToasts([]);
      setAnnouncement('');
      setLoading(false);
      return;
    }

    let cancelled = false;
    setLoading(true);
    refresh().finally(() => {
      if (!cancelled) setLoading(false);
    });

    // SSE stream with Authorization header via fetch + ReadableStream
    const controller = new AbortController();
    let reconnectTimer = null;
    let attempt = 0;

    const connectStream = async () => {
      if (cancelled) return;
      try {
        const res = await fetch('/api/notifications/stream', {
          method: 'GET',
          headers: {
            Authorization: `Bearer ${auth.token}`,
            Accept: 'text/event-stream',
          },
          signal: controller.signal,
        });

        if (!res.ok || !res.body) {
          throw new Error(`SSE status ${res.status}`);
        }

        attempt = 0;
        const reader = res.body.getReader();
        const decoder = new TextDecoder();
        let buffer = '';

        while (!cancelled) {
          const { value, done } = await reader.read();
          if (done) break;
          buffer += decoder.decode(value, { stream: true }).replace(/\r\n/g, '\n');

          let boundary = buffer.indexOf('\n\n');
          while (boundary !== -1) {
            const rawEvent = buffer.slice(0, boundary);
            buffer = buffer.slice(boundary + 2);
            boundary = buffer.indexOf('\n\n');

            let eventName = 'message';
            const dataLines = [];
            for (const line of rawEvent.split('\n')) {
              if (!line || line.startsWith(':')) continue;
              if (line.startsWith('event:')) {
                eventName = line.slice(6).trim();
              } else if (line.startsWith('data:')) {
                dataLines.push(line.slice(5).trimStart());
              }
            }

            if (eventName === 'job-notification' && dataLines.length > 0) {
              try {
                const payload = JSON.parse(dataLines.join('\n'));
                pushIncoming(payload, { showToast: true });
              } catch {
                // Ignore malformed event payload
              }
            }
          }
        }
      } catch {
        // Reconnect below unless aborted/unmounted
      }

      if (!cancelled && !controller.signal.aborted) {
        const delay = Math.min(15000, 2000 * Math.pow(2, attempt));
        attempt += 1;
        reconnectTimer = window.setTimeout(connectStream, delay);
      }
    };

    connectStream();

    // Fallback poll keeps notifications in sync even behind buffering proxies
    const pollId = window.setInterval(refresh, 25000);

    return () => {
      cancelled = true;
      controller.abort();
      if (reconnectTimer) window.clearTimeout(reconnectTimer);
      window.clearInterval(pollId);
    };
  }, [isStudent, auth.token, refresh, pushIncoming]);

  const markRead = useCallback(async (id) => {
    setItems(prev => prev.map(n => (n.id === id ? { ...n, read: true } : n)));
    try {
      const updated = await notificationsApi.markRead(id);
      setItems(prev => prev.map(n => (n.id === id ? updated : n)));
    } catch {
      refresh();
    }
  }, [refresh]);

  const markAllRead = useCallback(async () => {
    setItems(prev => prev.map(n => ({ ...n, read: true })));
    try {
      await notificationsApi.markAllRead();
    } catch {
      refresh();
    }
  }, [refresh]);

  const dismissToast = useCallback((id) => {
    setToasts(prev => prev.filter(t => t.id !== id));
  }, []);

  const unreadCount = useMemo(
    () => items.reduce((acc, n) => acc + (n.read ? 0 : 1), 0),
    [items]
  );

  const value = useMemo(() => ({
    isStudent,
    items,
    unreadCount,
    toasts,
    announcement,
    loading,
    latestJobVersion,
    markRead,
    markAllRead,
    dismissToast,
    refresh,
  }), [isStudent, items, unreadCount, toasts, announcement, loading, latestJobVersion, markRead, markAllRead, dismissToast, refresh]);

  return (
    <NotificationContext.Provider value={value}>
      {children}
    </NotificationContext.Provider>
  );
}

export function useNotifications() {
  return useContext(NotificationContext);
}
