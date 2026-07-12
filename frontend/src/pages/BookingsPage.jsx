import { useState } from "react";
import Panel from "../components/ui/Panel";
import SmartForm from "../components/ui/SmartForm";

export default function BookingsPage({ bookings, assets = [], onCreate }) {
  const [currentDate, setCurrentDate] = useState(new Date().toISOString().split('T')[0]);

  // Filter for shared/bookable assets
  const bookableResources = assets.filter(a => a.shared);

  // Group bookings by resource for the selected date
  const selectedDateBookings = bookings.filter(b => b.starts.startsWith(currentDate) && b.status !== 'Cancelled');
  
  const getResourceBookings = (resourceName) => {
    return selectedDateBookings.filter(b => b.resource === resourceName);
  };

  const getSlotStyle = (start, end) => {
    const startHour = new Date(start).getHours();
    const endHour = new Date(end).getHours();
    const startMin = new Date(start).getMinutes();
    const endMin = new Date(end).getMinutes();
    
    // Timeline starts at 8 AM (0-indexed position) and ends at 6 PM (10 hours total)
    const baseHour = 8;
    const totalHours = 10;
    
    const startDecimal = (startHour - baseHour) + (startMin / 60);
    const endDecimal = (endHour - baseHour) + (endMin / 60);
    
    // Clamp values
    const s = Math.max(0, startDecimal);
    const e = Math.min(totalHours, endDecimal);
    
    return {
      left: `${(s / totalHours) * 100}%`,
      width: `${((e - s) / totalHours) * 100}%`
    };
  };

  return (
    <section className="split wide-left">
      <Panel title="Resource Timeline (8 AM - 6 PM)">
        <div style={{ marginBottom: '1rem', display: 'flex', alignItems: 'center', gap: '1rem' }}>
          <input 
            type="date" 
            value={currentDate} 
            onChange={e => setCurrentDate(e.target.value)}
            style={{ padding: '0.5rem', borderRadius: '4px', background: '#111', border: '1px solid #333', color: 'white' }}
          />
          <span style={{ color: '#888' }}>Showing timeline for {new Date(currentDate).toLocaleDateString()}</span>
        </div>
        
        <div className="timeline-container" style={{ background: 'rgba(255,255,255,0.02)', borderRadius: '8px', border: '1px solid #222', overflow: 'hidden' }}>
          {/* Header row with hours */}
          <div style={{ display: 'flex', borderBottom: '1px solid #333', paddingLeft: '150px', position: 'relative', height: '40px', alignItems: 'center' }}>
            {[8, 10, 12, 14, 16, 18].map(hour => (
              <div key={hour} style={{ position: 'absolute', left: `calc(150px + ${((hour - 8) / 10) * 100}%)`, transform: 'translateX(-50%)', color: '#666', fontSize: '0.8rem' }}>
                {hour}:00
              </div>
            ))}
          </div>
          
          {/* Resource rows */}
          {bookableResources.length === 0 ? (
            <div style={{ padding: '2rem', textAlign: 'center', color: '#888' }}>No shared resources available.</div>
          ) : (
            bookableResources.map(resource => (
              <div key={resource.id} style={{ display: 'flex', borderBottom: '1px solid #222', minHeight: '60px' }}>
                <div style={{ width: '150px', padding: '1rem', borderRight: '1px solid #333', background: 'rgba(0,0,0,0.2)', fontWeight: 500, fontSize: '0.9rem', display: 'flex', alignItems: 'center' }}>
                  {resource.name}
                </div>
                <div style={{ flex: 1, position: 'relative', background: 'repeating-linear-gradient(90deg, transparent, transparent calc(10% - 1px), #222 calc(10% - 1px), #222 10%)' }}>
                  {getResourceBookings(resource.name).map(booking => {
                    const style = getSlotStyle(booking.starts, booking.ends);
                    // Don't render if outside our 8am-6pm window completely
                    if (new Date(booking.ends).getHours() <= 8 || new Date(booking.starts).getHours() >= 18) return null;
                    return (
                      <div 
                        key={booking.id} 
                        style={{
                          position: 'absolute',
                          top: '10px',
                          bottom: '10px',
                          ...style,
                          background: booking.status === 'Ongoing' ? '#10b981' : '#3b82f6',
                          borderRadius: '4px',
                          padding: '0.25rem 0.5rem',
                          fontSize: '0.75rem',
                          whiteSpace: 'nowrap',
                          overflow: 'hidden',
                          textOverflow: 'ellipsis',
                          boxShadow: '0 2px 4px rgba(0,0,0,0.3)',
                          display: 'flex',
                          flexDirection: 'column',
                          justifyContent: 'center',
                          color: 'white'
                        }}
                        title={`${booking.owner} (${new Date(booking.starts).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})} - ${new Date(booking.ends).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})})`}
                      >
                        <strong>{booking.owner}</strong>
                      </div>
                    );
                  })}
                </div>
              </div>
            ))
          )}
        </div>
      </Panel>
      <Panel title="Create Booking">
        <SmartForm onSubmit={onCreate}>
          <select name="resource" required>
            <option value="">Select Resource...</option>
            {bookableResources.map(r => (
              <option key={r.id} value={r.name}>{r.name} ({r.category})</option>
            ))}
          </select>
          <input name="starts" type="datetime-local" required />
          <input name="ends" type="datetime-local" required />
          <button type="submit">Book Resource</button>
        </SmartForm>
      </Panel>
    </section>
  );
}
