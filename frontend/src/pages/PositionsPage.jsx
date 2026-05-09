import { useEffect, useState } from 'react';
import { loadPositions } from '../api';
import { formatMoney, formatDate } from '../format';

export default function PositionsPage() {
  const [positions, setPositions] = useState([]);

  useEffect(() => {
    loadPositions().then(setPositions);
  }, []);

  return (
    <section className="card">
      <div className="card-head">
        <h2>Cash positions</h2>
        <span className="subtle">Client-side rendering over the local API</span>
      </div>
      <div className="table">
        <div className="table-row table-head">
          <span>Entity</span>
          <span>Account</span>
          <span>Currency</span>
          <span>Value date</span>
          <span className="right">USD equivalent</span>
        </div>
        {positions.map((position) => (
          <div className="table-row" key={`${position.legalEntity}-${position.bankAccount}-${position.currency}`}>
            <span>{position.legalEntity}</span>
            <span>{position.bankAccount}</span>
            <span>{position.currency}</span>
            <span>{formatDate(position.valueDate)}</span>
            <span className="right">{formatMoney(position.usdEquivalent)}</span>
          </div>
        ))}
      </div>
    </section>
  );
}

