import { Check, X, Wrench, Play, CheckCircle } from "lucide-react";
import DataRow from "../components/ui/DataRow";
import Panel from "../components/ui/Panel";
import SmartForm from "../components/ui/SmartForm";

export default function MaintenancePage({ requests, assets = [], onRaise, onAdvance, onReject }) {
  const getActionButtons = (item) => {
    switch(item.status) {
      case "Pending":
        return (
          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <button onClick={() => onAdvance(item.id)} className="icon-btn" style={{ color: '#10b981' }} title="Approve"><Check size={16}/></button>
            <button onClick={() => onReject(item.id)} className="icon-btn" style={{ color: '#ef4444' }} title="Reject"><X size={16}/></button>
          </div>
        );
      case "Approved":
        return <button onClick={() => onAdvance(item.id)} className="icon-btn" style={{ color: '#3b82f6' }} title="Assign Technician"><Wrench size={16}/></button>;
      case "Assigned":
        return <button onClick={() => onAdvance(item.id)} className="icon-btn" style={{ color: '#f59e0b' }} title="Start Work"><Play size={16}/></button>;
      case "In Progress":
        return <button onClick={() => onAdvance(item.id)} className="icon-btn" style={{ color: '#10b981' }} title="Mark Resolved"><CheckCircle size={16}/></button>;
      default:
        return null;
    }
  };

  return (
    <section className="split">
      <Panel title="Maintenance Requests">
        <div className="table">
          {requests.map((item) => (
            <DataRow
              key={item.id}
              title={`${item.asset} - ${item.priority} Priority`}
              meta={item.issue}
              status={item.status}
              action={getActionButtons(item)}
            />
          ))}
          {requests.length === 0 && <p style={{ color: '#888', textAlign: 'center', padding: '1rem' }}>No maintenance requests.</p>}
        </div>
      </Panel>
      <Panel title="Raise Request">
        <SmartForm onSubmit={onRaise}>
          <select name="asset" required>
            <option value="">Select Asset...</option>
            {assets.map(a => <option key={a.id} value={a.tag}>{a.tag} - {a.name}</option>)}
          </select>
          <textarea name="issue" placeholder="Describe the issue in detail" required rows="4" />
          <select name="priority" required>
            <option value="Low">Low</option>
            <option value="Medium">Medium</option>
            <option value="High">High</option>
            <option value="Critical">Critical</option>
          </select>
          <button type="submit">Submit Request</button>
        </SmartForm>
      </Panel>
    </section>
  );
}
