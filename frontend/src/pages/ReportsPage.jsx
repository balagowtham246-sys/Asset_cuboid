import React, { useMemo } from 'react';
import { BarChart, Bar, XAxis, YAxis, Tooltip, ResponsiveContainer, PieChart, Pie, Cell } from 'recharts';
import Panel from "../components/ui/Panel";
import Metric from "../components/ui/Metric";

const COLORS = ['#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6'];

export default function ReportsPage({ assets, bookings, maintenance, allocations = [] }) {
  const utilizationData = useMemo(() => {
    const data = [
      { name: 'Mon', bookings: 0 },
      { name: 'Tue', bookings: 0 },
      { name: 'Wed', bookings: 0 },
      { name: 'Thu', bookings: 0 },
      { name: 'Fri', bookings: 0 },
      { name: 'Sat', bookings: 0 },
      { name: 'Sun', bookings: 0 },
    ];
    bookings.forEach(b => {
      const day = new Date(b.starts).getDay();
      const index = day === 0 ? 6 : day - 1; // 0 is Sunday, so map to 6
      data[index].bookings += 1;
    });
    return data;
  }, [bookings]);

  const maintenanceStatusData = useMemo(() => {
    const counts = {};
    maintenance.forEach(m => {
      counts[m.status] = (counts[m.status] || 0) + 1;
    });
    return Object.entries(counts).map(([name, value]) => ({ name, value }));
  }, [maintenance]);

  const assetConditionData = useMemo(() => {
    const counts = {};
    assets.forEach(a => {
      const cond = a.condition || 'Unknown';
      counts[cond] = (counts[cond] || 0) + 1;
    });
    return Object.entries(counts).map(([name, value]) => ({ name, value }));
  }, [assets]);

  return (
    <section className="stack">
      <div className="three-column">
        <Panel title="Total Bookings">
          <Metric label="All time bookings" value={bookings.length} />
        </Panel>
        <Panel title="Maintenance Frequency">
          <Metric label="Open requests" value={maintenance.filter(item => item.status !== "Resolved").length} />
        </Panel>
        <Panel title="Retirement Watch">
          <Metric label="Assets in poor condition" value={assets.filter(item => item.condition === "Poor").length} />
        </Panel>
      </div>

      <div className="split">
        <Panel title="Booking Utilization Trends (By Day)">
          <div style={{ width: '100%', height: 300 }}>
            <ResponsiveContainer>
              <BarChart data={utilizationData} margin={{ top: 20, right: 30, left: 0, bottom: 0 }}>
                <XAxis dataKey="name" stroke="#888" />
                <YAxis stroke="#888" />
                <Tooltip contentStyle={{ background: '#222', border: '1px solid #444', borderRadius: '8px' }} />
                <Bar dataKey="bookings" fill="#3b82f6" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Panel>

        <Panel title="Asset Conditions">
          <div style={{ width: '100%', height: 300, display: 'flex', alignItems: 'center', justifyContent: 'center' }}>
            {assetConditionData.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={assetConditionData}
                    cx="50%"
                    cy="50%"
                    innerRadius={60}
                    outerRadius={100}
                    paddingAngle={5}
                    dataKey="value"
                    label={({ name, percent }) => `${name} ${(percent * 100).toFixed(0)}%`}
                    labelLine={false}
                  >
                    {assetConditionData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={COLORS[index % COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip contentStyle={{ background: '#222', border: '1px solid #444', borderRadius: '8px', color: 'white' }} itemStyle={{ color: 'white' }} />
                </PieChart>
              </ResponsiveContainer>
            ) : (
              <p style={{ color: '#888' }}>No condition data available.</p>
            )}
          </div>
        </Panel>
      </div>

      <div className="split">
        <Panel title="Maintenance Breakdown by Status">
          <div style={{ width: '100%', height: 300 }}>
            <ResponsiveContainer>
              <BarChart layout="vertical" data={maintenanceStatusData} margin={{ top: 20, right: 30, left: 40, bottom: 0 }}>
                <XAxis type="number" stroke="#888" />
                <YAxis dataKey="name" type="category" stroke="#888" />
                <Tooltip contentStyle={{ background: '#222', border: '1px solid #444', borderRadius: '8px' }} />
                <Bar dataKey="value" fill="#10b981" radius={[0, 4, 4, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </Panel>
      </div>
    </section>
  );
}
