import { useState } from "react";
import { Search, Eye } from "lucide-react";
import DataRow from "../components/ui/DataRow";
import Panel from "../components/ui/Panel";
import SmartForm from "../components/ui/SmartForm";

export default function AssetsPage({ assets, allocations = [], maintenance = [], onRegister }) {
  const [search, setSearch] = useState("");
  const [filterCategory, setFilterCategory] = useState("");
  const [filterStatus, setFilterStatus] = useState("");
  const [selectedAsset, setSelectedAsset] = useState(null);

  const categories = [...new Set(assets.map(a => a.category))];
  const statuses = [...new Set(assets.map(a => a.status))];

  const filteredAssets = assets.filter(a => {
    if (search && !a.name.toLowerCase().includes(search.toLowerCase()) && !a.tag.toLowerCase().includes(search.toLowerCase()) && !a.serial?.toLowerCase().includes(search.toLowerCase())) return false;
    if (filterCategory && a.category !== filterCategory) return false;
    if (filterStatus && a.status !== filterStatus) return false;
    return true;
  });

  const getAssetHistory = (assetTag) => {
    const assetAllocs = allocations.filter(a => a.assetTag === assetTag).map(a => ({
      date: a.expectedReturn || 'Ongoing',
      type: 'Allocation',
      desc: `Allocated to ${a.holder}`
    }));
    const assetMaint = maintenance.filter(m => m.asset === assetTag).map(m => ({
      date: 'Recent',
      type: 'Maintenance',
      desc: `${m.issue} (${m.status})`
    }));
    return [...assetAllocs, ...assetMaint];
  };

  return (
    <section className="split wide-left">
      <Panel title="Asset Directory">
        <div style={{ display: 'flex', gap: '1rem', marginBottom: '1rem' }}>
          <div style={{ flex: 1, position: 'relative' }}>
            <Search size={16} style={{ position: 'absolute', left: '10px', top: '10px', color: '#666' }} />
            <input 
              placeholder="Search by tag, name or serial..." 
              value={search}
              onChange={e => setSearch(e.target.value)}
              style={{ paddingLeft: '34px', width: '100%', padding: '8px', borderRadius: '4px', border: '1px solid #333', background: 'rgba(255,255,255,0.05)', color: 'white' }}
            />
          </div>
          <select value={filterCategory} onChange={e => setFilterCategory(e.target.value)} style={{ padding: '8px', borderRadius: '4px', border: '1px solid #333', background: '#111', color: 'white' }}>
            <option value="">All Categories</option>
            {categories.map(c => <option key={c} value={c}>{c}</option>)}
          </select>
          <select value={filterStatus} onChange={e => setFilterStatus(e.target.value)} style={{ padding: '8px', borderRadius: '4px', border: '1px solid #333', background: '#111', color: 'white' }}>
            <option value="">All Statuses</option>
            {statuses.map(s => <option key={s} value={s}>{s}</option>)}
          </select>
        </div>
        <div className="table">
          {filteredAssets.map((asset) => (
            <DataRow
              key={asset.id}
              title={`${asset.tag} - ${asset.name}`}
              meta={`${asset.category} - ${asset.location} - ${asset.condition}`}
              status={asset.status}
              action={<button onClick={() => setSelectedAsset(asset)} className="icon-btn"><Eye size={16}/></button>}
            />
          ))}
          {filteredAssets.length === 0 && <p style={{ color: '#888', textAlign: 'center', padding: '1rem' }}>No assets found matching filters.</p>}
        </div>
      </Panel>
      <Panel title="Register Asset">
        <SmartForm onSubmit={onRegister}>
          <input name="name" placeholder="Asset name" required />
          <input name="category" placeholder="Category" required />
          <input name="serial" placeholder="Serial number" />
          <input name="location" placeholder="Location" />
          <input name="acquisitionDate" type="date" placeholder="Acquisition Date" />
          <input name="acquisitionCost" type="number" step="0.01" placeholder="Acquisition Cost ($)" />
          <input name="photoUrl" placeholder="Photo URL (optional)" />
          <label className="check"><input name="shared" type="checkbox" /> Shared/bookable</label>
          <button type="submit">Register</button>
        </SmartForm>
      </Panel>

      {selectedAsset && (
        <div className="modal-overlay" onClick={() => setSelectedAsset(null)} style={{ position: 'fixed', inset: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000, backdropFilter: 'blur(4px)' }}>
          <div className="modal-content" onClick={e => e.stopPropagation()} style={{ background: '#1a1a1a', padding: '2rem', borderRadius: '12px', width: '500px', maxWidth: '90%', border: '1px solid #333', boxShadow: '0 10px 30px rgba(0,0,0,0.5)' }}>
            <h2 style={{ marginTop: 0, marginBottom: '1rem' }}>{selectedAsset.tag} - {selectedAsset.name}</h2>
            {selectedAsset.photoUrl && <img src={selectedAsset.photoUrl} alt="Asset" style={{ width: '100%', maxHeight: '200px', objectFit: 'cover', borderRadius: '8px', marginBottom: '1rem' }} />}
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem', marginBottom: '1.5rem', color: '#ccc', fontSize: '0.9rem' }}>
              <div><strong>Category:</strong> {selectedAsset.category}</div>
              <div><strong>Status:</strong> {selectedAsset.status}</div>
              <div><strong>Serial:</strong> {selectedAsset.serial || 'N/A'}</div>
              <div><strong>Location:</strong> {selectedAsset.location || 'N/A'}</div>
              <div><strong>Condition:</strong> {selectedAsset.condition}</div>
              <div><strong>Shared/Bookable:</strong> {selectedAsset.shared ? "Yes" : "No"}</div>
              <div><strong>Acquisition Date:</strong> {selectedAsset.acquisitionDate || 'N/A'}</div>
              <div><strong>Acquisition Cost:</strong> {selectedAsset.acquisitionCost ? `$${selectedAsset.acquisitionCost}` : 'N/A'}</div>
            </div>
            
            <h3 style={{ fontSize: '1.1rem', marginBottom: '0.5rem' }}>Asset History</h3>
            <div style={{ background: '#0f0f0f', padding: '1rem', borderRadius: '8px', maxHeight: '200px', overflowY: 'auto', marginBottom: '1.5rem' }}>
              {getAssetHistory(selectedAsset.tag).length === 0 ? (
                <p style={{ color: '#888', fontStyle: 'italic', margin: 0 }}>No history available for this asset.</p>
              ) : (
                <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
                  {getAssetHistory(selectedAsset.tag).map((h, i) => (
                    <div key={i} style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid #222', paddingBottom: '0.5rem' }}>
                      <div>
                        <span style={{ color: h.type === 'Maintenance' ? '#ff9800' : '#4caf50', fontWeight: 'bold', marginRight: '0.5rem' }}>{h.type}</span>
                        <span style={{ color: '#ccc' }}>{h.desc}</span>
                      </div>
                      <span style={{ color: '#666', fontSize: '0.85rem' }}>{h.date}</span>
                    </div>
                  ))}
                </div>
              )}
            </div>
            
            <button onClick={() => setSelectedAsset(null)} style={{ width: '100%', padding: '0.75rem', background: '#333', color: 'white', border: '1px solid #444', borderRadius: '8px', cursor: 'pointer', fontWeight: 500 }}>Close Details</button>
          </div>
        </div>
      )}
    </section>
  );
}
