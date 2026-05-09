import { useEffect, useState } from 'react';
import { loadCounterparties } from '../api';
import { formatMoney } from '../format';

export default function CounterpartiesPage() {
  const [counterparties, setCounterparties] = useState([]);

  useEffect(() => {
    loadCounterparties().then(setCounterparties);
  }, []);

  return (
    <section className="card">
      <div className="card-head">
        <h2>Counterparty roster</h2>
        <span className="subtle">Exposure limit oversight for the local bank roster</span>
      </div>
      <div className="table">
        <div className="table-row table-head">
          <span>Name</span>
          <span>Status</span>
          <span className="right">Limit</span>
          <span className="right">Current exposure</span>
        </div>
        {counterparties.map((counterparty) => (
          <div className="table-row" key={counterparty.id}>
            <span>{counterparty.name}</span>
            <span>{counterparty.active ? 'Active' : 'Inactive'}</span>
            <span className="right">{formatMoney(counterparty.exposureLimitUsd)}</span>
            <span className="right">{formatMoney(counterparty.currentExposureUsd)}</span>
          </div>
        ))}
      </div>
    </section>
  );
}

