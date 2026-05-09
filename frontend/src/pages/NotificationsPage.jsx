import { useEffect, useState } from 'react';
import { loadNotifications, markNotificationRead } from '../api';
import { formatDate } from '../format';

export default function NotificationsPage({ refreshNotifications }) {
  const [notifications, setNotifications] = useState([]);

  async function refresh() {
    const rows = await loadNotifications();
    setNotifications(rows);
  }

  useEffect(() => {
    refresh();
  }, []);

  async function handleMarkRead(id) {
    await markNotificationRead(id);
    await refresh();
    await refreshNotifications();
  }

  return (
    <section className="card">
      <div className="card-head">
        <h2>Notification center</h2>
        <span className="subtle">No external messaging dependency</span>
      </div>
      <div className="stack">
        {notifications.map((item) => (
          <article className={`notification ${item.unread ? 'unread' : 'read'}`} key={item.id}>
            <div>
              <strong>{item.type}</strong>
              <div className="subtle">{item.message}</div>
              <div className="subtle">{formatDate(item.createdAt)}</div>
            </div>
            <div className="notification-actions">
              <span className="status status-muted">{item.unread ? 'Unread' : 'Read'}</span>
              {item.unread ? (
                <button className="button secondary" type="button" onClick={() => handleMarkRead(item.id)}>
                  Mark read
                </button>
              ) : null}
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}

