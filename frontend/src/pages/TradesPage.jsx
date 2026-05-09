import { useEffect, useState } from 'react';
import { createTrade, loadCounterparties, loadTrades } from '../api';
import { formatMoney, formatDate, statusTone } from '../format';

const initialForm = {
  type: 'SPOT',
  currencyPair: 'EUR/USD',
  notionalUsdEquivalent: '250000',
  counterpartyId: 'CP-01',
  valueDate: '',
};

export default function TradesPage({ refreshNotifications }) {
  const [trades, setTrades] = useState([]);
  const [counterparties, setCounterparties] = useState([]);
  const [form, setForm] = useState(initialForm);
  const [message, setMessage] = useState('');

  useEffect(() => {
    Promise.all([loadTrades(), loadCounterparties()]).then(([tradeRows, counterpartiesRows]) => {
      setTrades(tradeRows);
      setCounterparties(counterpartiesRows);
      setForm((current) => ({
        ...current,
        counterpartyId: current.counterpartyId || counterpartiesRows[0]?.id || '',
      }));
    });
  }, []);

  async function handleSubmit(event) {
    event.preventDefault();
    setMessage('');

    const trade = await createTrade({
      type: form.type,
      currencyPair: form.currencyPair,
      notionalUsdEquivalent: Number(form.notionalUsdEquivalent),
      counterpartyId: form.counterpartyId,
      valueDate: form.valueDate || new Date().toISOString().slice(0, 10),
    });

    const latestTrades = await loadTrades();
    setTrades(latestTrades);
    setMessage(`Trade ${trade.id} ${trade.status.toLowerCase().replaceAll('_', ' ')}.`);
    await refreshNotifications();
  }

  return (
    <div className="stack">
      <section className="card">
        <div className="card-head">
          <h2>Book trade</h2>
          <span className="subtle">High value requests are routed to the approval queue</span>
        </div>
        <form className="form grid two-up" onSubmit={handleSubmit}>
          <label className="field">
            <span>Type</span>
            <select value={form.type} onChange={(event) => setForm({ ...form, type: event.target.value })}>
              <option>SPOT</option>
              <option>FORWARD</option>
              <option>SWAP</option>
            </select>
          </label>
          <label className="field">
            <span>Counterparty</span>
            <select value={form.counterpartyId} onChange={(event) => setForm({ ...form, counterpartyId: event.target.value })}>
              {counterparties.map((counterparty) => (
                <option key={counterparty.id} value={counterparty.id}>
                  {counterparty.name}
                </option>
              ))}
            </select>
          </label>
          <label className="field">
            <span>Currency pair</span>
            <input value={form.currencyPair} onChange={(event) => setForm({ ...form, currencyPair: event.target.value })} />
          </label>
          <label className="field">
            <span>USD equivalent</span>
            <input
              type="number"
              min="1"
              step="1"
              value={form.notionalUsdEquivalent}
              onChange={(event) => setForm({ ...form, notionalUsdEquivalent: event.target.value })}
            />
          </label>
          <label className="field">
            <span>Value date</span>
            <input
              type="date"
              value={form.valueDate}
              onChange={(event) => setForm({ ...form, valueDate: event.target.value })}
            />
          </label>
          <div className="field align-end">
            <button className="button" type="submit">Submit trade</button>
          </div>
        </form>
        {message ? <p className="notice">{message}</p> : null}
      </section>

      <section className="card">
        <div className="card-head">
          <h2>Trade blotter</h2>
          <span className="subtle">Most recent rows first</span>
        </div>
        <div className="table">
          <div className="table-row table-head">
            <span>Trade</span>
            <span>Counterparty</span>
            <span>Pair</span>
            <span>Value date</span>
            <span className="right">Notional</span>
          </div>
          {trades.map((trade) => (
            <div className="table-row" key={trade.id}>
              <span>
                <strong>{trade.id}</strong>
                <div className={`status status-${statusTone(trade.status)}`}>{trade.status}</div>
              </span>
              <span>{trade.counterpartyId}</span>
              <span>{trade.currencyPair}</span>
              <span>{formatDate(trade.valueDate)}</span>
              <span className="right">{formatMoney(trade.notionalUsdEquivalent)}</span>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
