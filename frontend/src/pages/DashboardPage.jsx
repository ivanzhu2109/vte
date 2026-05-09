import { useEffect, useState } from 'react';
import { loadDashboard } from '../api';
import { formatMoney, formatDate, statusTone } from '../format';

export default function DashboardPage() {
  const [dashboard, setDashboard] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    loadDashboard()
      .then(setDashboard)
      .catch((err) => setError(err.message));
  }, []);

  if (error) {
    return <section className="card error">{error}</section>;
  }

  if (!dashboard) {
    return <section className="card">Loading treasury snapshot...</section>;
  }

  const topPositions = dashboard.positions.slice(0, 3);
  const recentTrades = dashboard.trades.slice(0, 3);

  return (
    <div className="stack">
      <section className="metrics">
        <article className="card metric">
          <span className="metric-label">Total cash</span>
          <strong>{formatMoney(dashboard.totalUsdPosition)}</strong>
        </article>
        <article className="card metric">
          <span className="metric-label">Exposure</span>
          <strong>{formatMoney(dashboard.totalExposureUsd)}</strong>
        </article>
        <article className="card metric">
          <span className="metric-label">Unread alerts</span>
          <strong>{dashboard.unreadNotifications}</strong>
        </article>
      </section>

      <section className="grid two-up">
        <article className="card">
          <div className="card-head">
            <h2>Position mix</h2>
            <span className="subtle">Top holdings by USD equivalent</span>
          </div>
          <div className="list">
            {topPositions.map((position) => (
              <div className="list-row" key={`${position.currency}-${position.bankAccount}`}>
                <div>
                  <strong>{position.currency}</strong>
                  <div className="subtle">
                    {position.legalEntity} · {position.bankAccount}
                  </div>
                </div>
                <div className="amount">{formatMoney(position.usdEquivalent)}</div>
              </div>
            ))}
          </div>
        </article>

        <article className="card">
          <div className="card-head">
            <h2>Recent trades</h2>
            <span className="subtle">Latest booking activity</span>
          </div>
          <div className="list">
            {recentTrades.map((trade) => (
              <div className="list-row" key={trade.id}>
                <div>
                  <strong>{trade.currencyPair}</strong>
                  <div className="subtle">
                    {trade.type} · {trade.counterpartyId} · {formatDate(trade.valueDate)}
                  </div>
                </div>
                <div className={`status status-${statusTone(trade.status)}`}>{trade.status}</div>
              </div>
            ))}
          </div>
        </article>
      </section>

      <section className="card">
        <div className="card-head">
          <h2>Notifications</h2>
          <span className="subtle">Live from the embedded alert center</span>
        </div>
        <div className="list">
          {dashboard.notifications.slice(0, 4).map((item) => (
            <div className="list-row" key={item.id}>
              <div>
                <strong>{item.type}</strong>
                <div className="subtle">{item.message}</div>
              </div>
              <span className={`status ${item.unread ? 'status-warning' : 'status-muted'}`}>
                {item.unread ? 'Unread' : 'Read'}
              </span>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
