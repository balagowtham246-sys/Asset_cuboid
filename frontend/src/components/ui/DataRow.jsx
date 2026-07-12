export default function DataRow({ title, meta, status, action }) {
  return (
    <div className="data-row">
      <div>
        <strong>{title}</strong>
        <span>{meta}</span>
      </div>
      <div className="row-actions">
        <em>{status}</em>
        {action}
      </div>
    </div>
  );
}
