import { useState } from "react";
import DataRow from "../components/ui/DataRow";
import Panel from "../components/ui/Panel";
import SmartForm from "../components/ui/SmartForm";

export default function AuditsPage({ audits, assets = [], onCreate, onRecordResult, onClose }) {
  const [activeCycleId, setActiveCycleId] = useState(null);

  const getDiscrepancyReport = (audit) => {
    const discrepancies = audit.results.filter(r => r.result === "Missing" || r.result === "Damaged");
    if (discrepancies.length === 0) return "No discrepancies found. Audit clean.";
    return `${discrepancies.length} discrepancy/discrepancies found:\n` + 
      discrepancies.map(d => `- ${d.asset}: ${d.result}`).join('\n');
  };

  const handleRecordResult = (e) => {
    e.preventDefault();
    if (!activeCycleId) {
      alert("Please select an audit cycle first.");
      return;
    }
    const fd = new FormData(e.target);
    const assetTag = fd.get("assetTag");
    const asset = assets.find(a => a.tag === assetTag);
    if (!asset) {
      alert("Asset not found!");
      return;
    }
    onRecordResult(activeCycleId, asset.id, assetTag, fd.get("result"), fd.get("notes"));
    e.target.reset();
  };

  return (
    <section className="split">
      <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
        <Panel title="Create Audit Cycle">
          <SmartForm onSubmit={onCreate}>
            <input name="name" placeholder="Audit Name (e.g. Q4 Hardware Audit)" required />
            <input name="scope" placeholder="Scope (e.g. IT Department)" required />
            <input name="startsOn" type="date" required />
            <input name="endsOn" type="date" required />
            <button type="submit">Create Cycle</button>
          </SmartForm>
        </Panel>
        
        <Panel title="Record Audit Result">
          <form onSubmit={handleRecordResult} style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
            <select value={activeCycleId || ""} onChange={(e) => setActiveCycleId(Number(e.target.value))} required style={{ padding: '0.75rem', borderRadius: '4px', background: '#111', border: '1px solid #333', color: 'white' }}>
              <option value="" disabled>Select Active Audit Cycle...</option>
              {audits.filter(a => !a.locked).map(a => <option key={a.id} value={a.id}>{a.name}</option>)}
            </select>
            <select name="assetTag" required style={{ padding: '0.75rem', borderRadius: '4px', background: '#111', border: '1px solid #333', color: 'white' }}>
              <option value="">Select Asset...</option>
              {assets.map(a => <option key={a.id} value={a.tag}>{a.tag} - {a.name}</option>)}
            </select>
            <select name="result" required style={{ padding: '0.75rem', borderRadius: '4px', background: '#111', border: '1px solid #333', color: 'white' }}>
              <option value="VERIFIED">Verified (Present & Intact)</option>
              <option value="MISSING">Missing</option>
              <option value="DAMAGED">Damaged</option>
            </select>
            <textarea name="notes" placeholder="Notes (Optional)" rows="2" style={{ padding: '0.75rem', borderRadius: '4px', background: '#111', border: '1px solid #333', color: 'white' }}></textarea>
            <button type="submit" disabled={!activeCycleId} style={{ padding: '0.75rem', background: '#3b82f6', color: 'white', border: 'none', borderRadius: '4px', cursor: 'pointer' }}>Record Result</button>
          </form>
        </Panel>
      </div>

      <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
        {audits.map((audit) => (
          <Panel key={audit.id} title={`${audit.name} (${audit.status})`} action={<button disabled={audit.locked} onClick={() => onClose(audit.id)} className="btn-small" style={{ opacity: audit.locked ? 0.5 : 1 }}>Close Cycle</button>}>
            <div className="table" style={{ maxHeight: '300px', overflowY: 'auto' }}>
              {audit.results.map((result) => (
                <DataRow 
                  key={result.asset} 
                  title={result.asset} 
                  meta={`Auditor: ${result.auditor}`} 
                  status={<span style={{ color: result.result === 'Verified' ? '#10b981' : '#ef4444' }}>{result.result}</span>} 
                />
              ))}
              {audit.results.length === 0 && <p style={{ color: '#888', textAlign: 'center', padding: '1rem' }}>No results recorded yet.</p>}
            </div>
            {audit.locked && (
              <div style={{ marginTop: '1rem', padding: '1rem', background: 'rgba(239, 68, 68, 0.1)', border: '1px solid #ef4444', borderRadius: '4px' }}>
                <h4 style={{ margin: '0 0 0.5rem 0', color: '#ef4444' }}>Discrepancy Report</h4>
                <pre style={{ margin: 0, whiteSpace: 'pre-wrap', color: '#ccc', fontFamily: 'inherit', fontSize: '0.9rem' }}>
                  {getDiscrepancyReport(audit)}
                </pre>
              </div>
            )}
          </Panel>
        ))}
        {audits.length === 0 && <p style={{ color: '#888', textAlign: 'center', padding: '2rem' }}>No audit cycles available.</p>}
      </div>
    </section>
  );
}
