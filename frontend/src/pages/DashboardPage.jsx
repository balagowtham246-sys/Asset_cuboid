import AlertRow from "../components/ui/AlertRow";
import FeedItem from "../components/ui/FeedItem";
import Metric from "../components/ui/Metric";
import Panel from "../components/ui/Panel";
import { AlertCircle } from "lucide-react";

export default function DashboardPage({ metrics, role, activity }) {
  const cards = [
    ["Assets Available", metrics.available],
    ["Assets Allocated", metrics.allocated],
    ["Maintenance Today", metrics.maintenanceToday],
    ["Active Bookings", metrics.activeBookings],
    ["Pending Transfers", metrics.pendingTransfers],
    ["Upcoming Returns", metrics.upcomingReturns]
  ];

  return (
    <section className="stack">
      <div className="kpis">
        {cards.map(([label, value]) => <Metric key={label} label={label} value={value} />)}
      </div>
      
      {metrics.overdue.length > 0 && (
        <div style={{ background: 'rgba(239, 68, 68, 0.1)', border: '1px solid #ef4444', borderRadius: '12px', padding: '1.5rem', display: 'flex', flexDirection: 'column', gap: '1rem', boxShadow: '0 8px 32px rgba(239, 68, 68, 0.1)' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', color: '#ef4444' }}>
            <AlertCircle size={24} />
            <h3 style={{ margin: 0, fontSize: '1.25rem' }}>Attention Required: Overdue Returns</h3>
          </div>
          <div style={{ display: 'grid', gap: '0.5rem' }}>
            {metrics.overdue.map((item) => (
              <div key={item.id} style={{ display: 'flex', justifyContent: 'space-between', background: 'rgba(0,0,0,0.2)', padding: '1rem', borderRadius: '8px' }}>
                <strong>{item.assetTag}</strong>
                <span>{item.holder} missed return on {new Date(item.expectedReturn).toLocaleDateString()}</span>
              </div>
            ))}
          </div>
        </div>
      )}

      <div className="split">
        <Panel title="Quick Actions">
          <div className="quick-grid" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(150px, 1fr))', gap: '1rem' }}>
            {role !== "EMPLOYEE" && <button style={{ padding: '1rem', background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '8px', cursor: 'pointer', color: 'white', transition: 'all 0.2s' }}>Register Asset</button>}
            <button style={{ padding: '1rem', background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '8px', cursor: 'pointer', color: 'white', transition: 'all 0.2s' }}>Book Resource</button>
            <button style={{ padding: '1rem', background: 'rgba(255,255,255,0.05)', border: '1px solid rgba(255,255,255,0.1)', borderRadius: '8px', cursor: 'pointer', color: 'white', transition: 'all 0.2s' }}>Raise Maintenance</button>
          </div>
        </Panel>
        
        <Panel title="Recent Operational Feed">
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
            {activity.slice(0, 5).map((item) => <FeedItem key={item.id} item={item} />)}
            {activity.length === 0 && <p style={{ color: '#888', textAlign: 'center' }}>No recent activity.</p>}
          </div>
        </Panel>
      </div>
    </section>
  );
}
