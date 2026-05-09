const money = new Intl.NumberFormat('en-US', {
  style: 'currency',
  currency: 'USD',
  maximumFractionDigits: 0,
});

const decimals = new Intl.NumberFormat('en-US', {
  minimumFractionDigits: 2,
  maximumFractionDigits: 4,
});

export function formatMoney(value) {
  return money.format(Number(value));
}

export function formatDecimal(value) {
  return decimals.format(Number(value));
}

export function formatDate(value) {
  return new Intl.DateTimeFormat('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
  }).format(new Date(value));
}

export function statusTone(status) {
  if (status === 'BOOKED') return 'success';
  if (status === 'PENDING_APPROVAL') return 'warning';
  return 'danger';
}

