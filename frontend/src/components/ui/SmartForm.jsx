export default function SmartForm({ onSubmit, children }) {
  return (
    <form onSubmit={(event) => {
      event.preventDefault();
      onSubmit(new FormData(event.currentTarget));
      event.currentTarget.reset();
    }}>
      {children}
    </form>
  );
}
