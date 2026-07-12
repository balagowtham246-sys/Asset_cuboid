import Panel from "../components/ui/Panel";
import { Clock, User, Target, Activity } from "lucide-react";

export default function ActivityPage({ activity }) {
  const getBadgeColor = (tone) => {
    if (tone === "success") return "#10b981";
    if (tone === "danger") return "#ef4444";
    if (tone === "warning") return "#f59e0b";
    return "#3b82f6";
  };

  return (
    <Panel title="System Audit & Activity Log">
      <div className="table-responsive">
        <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left', fontSize: '0.9rem' }}>
          <thead>
            <tr style={{ borderBottom: '1px solid #333', color: '#888' }}>
              <th style={{ padding: '1rem', fontWeight: 500 }}><div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}><Clock size={16}/> Timestamp</div></th>
              <th style={{ padding: '1rem', fontWeight: 500 }}><div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}><Activity size={16}/> Action</div></th>
              <th style={{ padding: '1rem', fontWeight: 500 }}><div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}><Target size={16}/> Entity Context</div></th>
              <th style={{ padding: '1rem', fontWeight: 500 }}><div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}><User size={16}/> Actor</div></th>
            </tr>
          </thead>
          <tbody>
            {activity.map((item) => (
              <tr key={item.id} style={{ borderBottom: '1px solid #222', transition: 'background 0.2s', ':hover': { background: 'rgba(255,255,255,0.02)' } }}>
                <td style={{ padding: '1rem', color: '#bbb' }}>{item.at}</td>
                <td style={{ padding: '1rem' }}>
                  <span style={{ 
                    display: 'inline-block', 
                    padding: '0.25rem 0.5rem', 
                    borderRadius: '4px', 
                    fontSize: '0.75rem', 
                    fontWeight: 600, 
                    backgroundColor: `${getBadgeColor(item.tone)}20`, 
                    color: getBadgeColor(item.tone),
                    border: `1px solid ${getBadgeColor(item.tone)}40`
                  }}>
                    {item.action || "SYSTEM_EVENT"}
                  </span>
                </td>
                <td style={{ padding: '1rem' }}>
                  <div style={{ display: 'flex', flexDirection: 'column' }}>
                    <span style={{ color: 'white' }}>{item.message}</span>
                    {item.entityType && <span style={{ color: '#666', fontSize: '0.8rem' }}>{item.entityType} #{item.entityId}</span>}
                  </div>
                </td>
                <td style={{ padding: '1rem', color: '#aaa' }}>{item.actor}</td>
              </tr>
            ))}
            {activity.length === 0 && (
              <tr>
                <td colSpan="4" style={{ padding: '2rem', textAlign: 'center', color: '#888' }}>No activity logs found.</td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </Panel>
  );
}
