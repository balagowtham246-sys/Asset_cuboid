import { useState } from "react";
import { ArrowRight, Check, X, RotateCcw } from "lucide-react";
import DataRow from "../components/ui/DataRow";
import Panel from "../components/ui/Panel";
import SmartForm from "../components/ui/SmartForm";

export default function AllocationsPage({ assets, allocations = [], transfers = [], onAllocate, onReturn, onRequestTransfer, onApproveTransfer, onRejectTransfer }) {
  const [returnModal, setReturnModal] = useState(null);

  const activeAllocations = allocations.filter(a => !a.status || a.status === 'ACTIVE' || a.status === 'Active' || (typeof a.status === 'string' && a.status.toLowerCase() !== 'returned' && a.status.toLowerCase() !== 'transferred'));

  const handleReturnSubmit = (e) => {
    e.preventDefault();
    const fd = new FormData(e.target);
    onReturn(returnModal, fd.get("condition"), fd.get("notes"));
    setReturnModal(null);
  };

  return (
    <section className="split">
      <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
        <Panel title="Active Allocations">
          <div className="table">
            {activeAllocations.map((item) => (
              <DataRow 
                key={item.id} 
                title={item.assetTag} 
                meta={item.holder} 
                status={<span style={{ color: item.overdue ? '#ef4444' : '#10b981' }}>{item.overdue ? "Overdue" : item.expectedReturn}</span>}
                action={<button onClick={() => setReturnModal(item.id)} className="icon-btn" title="Return Asset"><RotateCcw size={16} /></button>}
              />
            ))}
            {activeAllocations.length === 0 && <p style={{ color: '#888', textAlign: 'center', padding: '1rem' }}>No active allocations.</p>}
          </div>
        </Panel>

        <Panel title="Transfer Requests">
          <div className="table">
            {transfers.map((item) => (
              <DataRow 
                key={item.id} 
                title={`Asset ID: ${item.assetId}`} 
                meta={`${item.requestedBy} → ${item.requestedTo}`}
                status={item.status}
                action={item.status === 'Requested' && (
                  <div style={{ display: 'flex', gap: '0.5rem' }}>
                    <button onClick={() => onApproveTransfer(item.id)} className="icon-btn" style={{ color: '#10b981' }} title="Approve"><Check size={16}/></button>
                    <button onClick={() => onRejectTransfer(item.id)} className="icon-btn" style={{ color: '#ef4444' }} title="Reject"><X size={16}/></button>
                  </div>
                )}
              />
            ))}
            {transfers.length === 0 && <p style={{ color: '#888', textAlign: 'center', padding: '1rem' }}>No transfer requests.</p>}
          </div>
        </Panel>
      </div>

      <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
        <Panel title="Allocate Asset">
          <SmartForm onSubmit={onAllocate}>
            <select name="assetId" required>
              <option value="">Select Asset...</option>
              {assets.filter(a => a.status === 'Available' || a.status === 'Reserved').map((asset) => (
                <option key={asset.id} value={asset.id}>{asset.tag} - {asset.name}</option>
              ))}
            </select>
            <input name="holder" placeholder="Employee or department" required />
            <input name="expectedReturn" type="date" />
            <button type="submit">Allocate</button>
          </SmartForm>
        </Panel>

        <Panel title="Request Transfer">
          <SmartForm onSubmit={onRequestTransfer}>
            <select name="assetId" required>
              <option value="">Select currently allocated asset...</option>
              {assets.filter(a => a.status === 'Allocated').map((asset) => (
                <option key={asset.id} value={asset.id}>{asset.tag} - {asset.name}</option>
              ))}
            </select>
            <input name="requestedTo" placeholder="Transfer to (Employee Name)" required />
            <input name="reason" placeholder="Reason for transfer" required />
            <button type="submit">Request Transfer</button>
          </SmartForm>
        </Panel>
      </div>

      {returnModal && (
        <div className="modal-overlay" onClick={() => setReturnModal(null)} style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000, backdropFilter: 'blur(4px)' }}>
          <div className="modal-content" onClick={e => e.stopPropagation()} style={{ background: '#1a1a1a', padding: '2rem', borderRadius: '12px', width: '400px', maxWidth: '90%', border: '1px solid #333' }}>
            <h2 style={{ marginTop: 0, marginBottom: '1rem' }}>Return Asset</h2>
            <form onSubmit={handleReturnSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
              <div>
                <label style={{ display: 'block', marginBottom: '0.5rem', color: '#ccc' }}>Condition</label>
                <select name="condition" required style={{ width: '100%', padding: '0.75rem', borderRadius: '4px', background: '#111', border: '1px solid #333', color: 'white' }}>
                  <option value="Good">Good</option>
                  <option value="Fair">Fair</option>
                  <option value="Damaged">Damaged</option>
                  <option value="Lost">Lost</option>
                </select>
              </div>
              <div>
                <label style={{ display: 'block', marginBottom: '0.5rem', color: '#ccc' }}>Check-in Notes</label>
                <textarea name="notes" rows="3" style={{ width: '100%', padding: '0.75rem', borderRadius: '4px', background: '#111', border: '1px solid #333', color: 'white' }} placeholder="Any scratches or issues?"></textarea>
              </div>
              <div style={{ display: 'flex', gap: '1rem', marginTop: '0.5rem' }}>
                <button type="button" onClick={() => setReturnModal(null)} style={{ flex: 1, padding: '0.75rem', background: '#333', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}>Cancel</button>
                <button type="submit" style={{ flex: 1, padding: '0.75rem', background: '#3b82f6', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}>Confirm Return</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </section>
  );
}
