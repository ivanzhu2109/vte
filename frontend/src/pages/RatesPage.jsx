import { useEffect, useState } from 'react';
import { importRates, loadRates } from '../api';
import { formatDate, formatDecimal } from '../format';

const sampleImport = [
  {
    currencyPair: 'EUR/USD',
    tenor: '1M',
    bid: 1.0831,
    ask: 1.0836,
    mid: 1.08335,
    effectiveDate: new Date().toISOString().slice(0, 10),
  },
  {
    currencyPair: 'GBP/USD',
    tenor: '3M',
    bid: 1.2751,
    ask: 1.2759,
    mid: 1.2755,
    effectiveDate: new Date().toISOString().slice(0, 10),
  },
];

export default function RatesPage({ refreshNotifications }) {
  const [rates, setRates] = useState([]);
  const [message, setMessage] = useState('');

  async function refresh() {
    setRates(await loadRates());
  }

  useEffect(() => {
    refresh();
  }, []);

  async function handleImport() {
    await importRates(sampleImport);
    await refresh();
    setMessage(`Imported ${sampleImport.length} rate rows.`);
    await refreshNotifications();
  }

  return (
    <div className="stack">
      <section className="card">
        <div className="card-head">
          <h2>Rate book</h2>
          <span className="subtle">Daily bid, ask, and mid snapshots</span>
        </div>
        <button className="button" type="button" onClick={handleImport}>
          Import sample sheet
        </button>
        {message ? <p className="notice">{message}</p> : null}
      </section>

      <section className="card">
        <div className="table">
          <div className="table-row table-head">
            <span>Pair</span>
            <span>Tenor</span>
            <span className="right">Bid</span>
            <span className="right">Ask</span>
            <span className="right">Mid</span>
            <span>Effective date</span>
          </div>
          {rates.map((rate) => (
            <div className="table-row" key={`${rate.currencyPair}-${rate.tenor}-${rate.effectiveDate}`}>
              <span>{rate.currencyPair}</span>
              <span>{rate.tenor}</span>
              <span className="right">{formatDecimal(rate.bid)}</span>
              <span className="right">{formatDecimal(rate.ask)}</span>
              <span className="right">{formatDecimal(rate.mid)}</span>
              <span>{formatDate(rate.effectiveDate)}</span>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}

