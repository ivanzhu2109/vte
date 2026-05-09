async function request(path, options = {}) {
  const response = await fetch(path, {
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {}),
    },
    ...options,
  });

  if (!response.ok) {
    const text = await response.text();
    throw new Error(text || `Request failed for ${path}`);
  }

  return response.json();
}

export const loadDashboard = () => request('/api/dashboard');
export const loadPositions = () => request('/api/positions');
export const loadTrades = () => request('/api/trades');
export const loadCounterparties = () => request('/api/counterparties');
export const loadNotifications = () => request('/api/notifications');
export const loadRates = () => request('/api/rates');
export const loadAudit = () => request('/api/audit');
export const markNotificationRead = (id) => request(`/api/notifications/${id}/read`, { method: 'PATCH' });

export const createTrade = (trade) =>
  request('/api/trades', {
    method: 'POST',
    body: JSON.stringify(trade),
  });

export const importRates = (quotes) =>
  request('/api/rates/import', {
    method: 'POST',
    body: JSON.stringify({ quotes }),
  });

