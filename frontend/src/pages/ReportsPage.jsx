export default function ReportsPage() {
  return (
    <section className="card">
      <div className="card-head">
        <h2>Reports</h2>
        <span className="subtle">Position summaries, blotters, and exposure views land here next</span>
      </div>
      <div className="stack">
        <p className="notice">
          This stage exposes the report workspace and the API surface. The PDF export flow is intentionally shallow for now.
        </p>
        <div className="grid two-up">
          <article className="panel">
            <strong>Daily position summary</strong>
            <p className="subtle">Filter by date, currency, and entity.</p>
          </article>
          <article className="panel">
            <strong>Trade blotter</strong>
            <p className="subtle">Booking activity with counterparty and status detail.</p>
          </article>
          <article className="panel">
            <strong>Exposure report</strong>
            <p className="subtle">Treasurer review queue for risk breaches.</p>
          </article>
          <article className="panel">
            <strong>Compliance export</strong>
            <p className="subtle">Local CSV output for audit review.</p>
          </article>
        </div>
      </div>
    </section>
  );
}

