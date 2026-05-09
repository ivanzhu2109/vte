import { useEffect, useState } from 'react';
import { loadAudit } from '../api';
import { formatDate } from '../format';

export default function AuditPage() {
  const [events, setEvents] = useState([]);

  useEffect(() => {
    loadAudit().then(setEvents);
  }, []);

  return (
    <section className="card">
      <div className="card-head">
        <h2>Audit log</h2>
        <span className="subtle">Append-only trail for local compliance review</span>
      </div>
      <div className="stack">
        {events.map((event) => (
          <article className="notification read" key={event.id}>
            <div>
              <strong>{event.action}</strong>
              <div className="subtle">
                {event.actor} · {event.subject}
              </div>
              <div className="subtle">
                {formatDate(event.occurredAt)} · {event.previousValue ?? '-'} {"->"} {event.newValue ?? '-'}
              </div>
            </div>
          </article>
        ))}
      </div>
    </section>
  );
}
