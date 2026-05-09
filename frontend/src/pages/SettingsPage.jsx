export default function SettingsPage() {
  return (
    <section className="card">
      <div className="card-head">
        <h2>Settings</h2>
        <span className="subtle">Security and workflow configuration surface</span>
      </div>
      <div className="grid two-up">
        <article className="panel">
          <strong>Session policy</strong>
          <p className="subtle">Thirty minute inactivity timeout placeholder.</p>
        </article>
        <article className="panel">
          <strong>Approval threshold</strong>
          <p className="subtle">High-value trade review is pre-wired in the backend service.</p>
        </article>
        <article className="panel">
          <strong>Rates retention</strong>
          <p className="subtle">Daily quote snapshots are capped in the local store.</p>
        </article>
        <article className="panel">
          <strong>Counterparty roster</strong>
          <p className="subtle">Local bank directory management starts with seeded data.</p>
        </article>
      </div>
    </section>
  );
}

