export default function AlertRow({ title, body }) {
  return (
    <div className="alert-row">
      <strong>{title}</strong>
      <span>{body}</span>
    </div>
  );
}
