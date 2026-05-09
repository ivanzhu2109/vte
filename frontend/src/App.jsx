import { NavLink, Route, Routes } from 'react-router-dom';
import { useEffect, useState } from 'react';
import DashboardPage from './pages/DashboardPage';
import PositionsPage from './pages/PositionsPage';
import TradesPage from './pages/TradesPage';
import CounterpartiesPage from './pages/CounterpartiesPage';
import NotificationsPage from './pages/NotificationsPage';
import RatesPage from './pages/RatesPage';
import AuditPage from './pages/AuditPage';
import ReportsPage from './pages/ReportsPage';
import SettingsPage from './pages/SettingsPage';
import { loadNotifications } from './api';

const navItems = [
  ['/', 'Dashboard'],
  ['/positions', 'Positions'],
  ['/trades', 'Trades'],
  ['/counterparties', 'Counterparties'],
  ['/notifications', 'Notifications'],
  ['/rates', 'Rates'],
  ['/audit', 'Audit'],
  ['/reports', 'Reports'],
  ['/settings', 'Settings'],
];

export default function App() {
  const [unreadCount, setUnreadCount] = useState(0);

  async function refreshNotifications() {
    const notifications = await loadNotifications();
    setUnreadCount(notifications.filter((item) => item.unread).length);
  }

  useEffect(() => {
    refreshNotifications().catch(() => setUnreadCount(0));
  }, []);

  return (
    <div className="app-shell">
      <header className="topbar">
        <div>
          <p className="eyebrow">VaultFX Treasury Engine</p>
          <h1>Cash, FX, counterparty risk, and notifications in one control room.</h1>
        </div>
        <div className="topbar-meta">
          <span className="pill">Unread alerts: {unreadCount}</span>
          <span className="pill muted">On-premise mode</span>
        </div>
      </header>

      <nav className="nav">
        {navItems.map(([to, label]) => (
          <NavLink
            key={to}
            to={to}
            end={to === '/'}
            className={({ isActive }) => `nav-link${isActive ? ' active' : ''}`}
          >
            {label}
          </NavLink>
        ))}
      </nav>

      <main className="content">
        <Routes>
          <Route path="/" element={<DashboardPage />} />
          <Route path="/positions" element={<PositionsPage />} />
          <Route path="/trades" element={<TradesPage refreshNotifications={refreshNotifications} />} />
          <Route path="/counterparties" element={<CounterpartiesPage />} />
          <Route path="/notifications" element={<NotificationsPage refreshNotifications={refreshNotifications} />} />
          <Route path="/rates" element={<RatesPage refreshNotifications={refreshNotifications} />} />
          <Route path="/audit" element={<AuditPage />} />
          <Route path="/reports" element={<ReportsPage />} />
          <Route path="/settings" element={<SettingsPage />} />
        </Routes>
      </main>
    </div>
  );
}
