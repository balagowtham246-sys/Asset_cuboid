import { useMemo, useState, useEffect } from "react";
import { LogOut, ShieldCheck } from "lucide-react";
import { seed } from "./data/seed";
import Sidebar from "./components/layout/Sidebar";
import DashboardPage from "./pages/DashboardPage";
import OrganizationPage from "./pages/OrganizationPage";
import AssetsPage from "./pages/AssetsPage";
import AllocationsPage from "./pages/AllocationsPage";
import BookingsPage from "./pages/BookingsPage";
import MaintenancePage from "./pages/MaintenancePage";
import AuditsPage from "./pages/AuditsPage";
import ReportsPage from "./pages/ReportsPage";
import ActivityPage from "./pages/ActivityPage";
import LoginPage from "./pages/LoginPage";
import RegisterPage from "./pages/RegisterPage";
import { useAuth } from "./context/AuthContext";

export default function App() {
  const { token, user, nav, logout } = useAuth();
  const [authView, setAuthView] = useState("login");
  const [page, setPage] = useState("Dashboard");
  
  const [assets, setAssets] = useState([]);
  const [allocations, setAllocations] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [maintenance, setMaintenance] = useState([]);
  const [audits, setAudits] = useState([]);
  const [activity, setActivity] = useState([]);
  const [transfers, setTransfers] = useState([]);

  // Default to Dashboard if page is not in nav
  const currentPage = (nav || []).includes(page) ? page : "Dashboard";

  // Helper for authenticated fetch
  const authFetch = async (url, options = {}) => {
    const headers = {
      ...options.headers,
      "Authorization": `Bearer ${token}`
    };
    const response = await fetch(url, { ...options, headers });
    if (response.status === 401) {
      logout();
      throw new Error("Unauthorized");
    }
    return response;
  };

  const fetchData = async () => {
    if (!token) return;
    try {
      const assetsRes = await authFetch("/api/assets");
      if (assetsRes.ok) {
        const data = await assetsRes.json();
        setAssets(data.map(a => ({
          id: a.id,
          tag: a.assetTag,
          name: a.name,
          category: a.category,
          serial: a.serialNumber,
          location: a.location,
          status: a.status === "AVAILABLE" ? "Available" : a.status === "ALLOCATED" ? "Allocated" : a.status === "UNDER_MAINTENANCE" ? "Under Maintenance" : a.status,
          shared: a.sharedBookable,
          condition: a.condition,
          acquisitionDate: a.acquisitionDate,
          acquisitionCost: a.acquisitionCost,
          photoUrl: a.photoUrl
        })));
      }

      const allocationsRes = await authFetch("/api/allocations");
      if (allocationsRes.ok) {
        const data = await allocationsRes.json();
        setAllocations(data.map(a => ({
          id: a.id,
          assetTag: a.assetTag,
          holder: a.holder,
          expectedReturn: a.expectedReturnDate,
          overdue: new Date(a.expectedReturnDate) < new Date() && a.status === "ACTIVE"
        })));
      }

      const bookingsRes = await authFetch("/api/bookings");
      if (bookingsRes.ok) {
        const data = await bookingsRes.json();
        setBookings(data.map(b => ({
          id: b.id,
          resource: b.resource,
          owner: b.owner,
          starts: b.startsAt,
          ends: b.endsAt,
          status: b.status === "UPCOMING" ? "Upcoming" : b.status === "ONGOING" ? "Ongoing" : b.status === "COMPLETED" ? "Completed" : "Cancelled"
        })));
      }

      const transfersRes = await authFetch("/api/transfers");
      if (transfersRes.ok) {
        const data = await transfersRes.json();
        setTransfers(data.map(t => ({
          id: t.id,
          assetId: t.assetId,
          requestedBy: t.requestedBy,
          requestedTo: t.requestedTo,
          status: t.status,
          reason: t.reason
        })));
      }

      const maintenanceRes = await authFetch("/api/maintenance-requests");
      if (maintenanceRes.ok) {
        const data = await maintenanceRes.json();
        setMaintenance(data.map(m => ({
          id: m.id,
          asset: m.assetTag,
          issue: m.issue,
          priority: m.priority === "CRITICAL" ? "Critical" : m.priority === "HIGH" ? "High" : m.priority === "MEDIUM" ? "Medium" : "Low",
          status: m.status === "PENDING" ? "Pending" : m.status === "APPROVED" ? "Approved" : m.status === "REJECTED" ? "Rejected" : m.status === "TECHNICIAN_ASSIGNED" ? "Assigned" : m.status === "IN_PROGRESS" ? "In Progress" : "Resolved"
        })));
      }

      const auditsRes = await authFetch("/api/audit-cycles");
      if (auditsRes.ok) {
        const data = await auditsRes.json();
        setAudits(data.map(a => ({
          id: a.id,
          name: a.name,
          status: a.status === "DRAFT" ? "Draft" : a.status === "ACTIVE" ? "Active" : "Closed",
          locked: a.status === "CLOSED",
          results: a.results.map(r => ({
            asset: r.assetTag,
            auditor: "Arun Menon",
            result: r.result === "VERIFIED" ? "Verified" : r.result === "DAMAGED" ? "Damaged" : "Missing"
          }))
        })));
      }

      const logsRes = await authFetch("/api/activity-logs");
      if (logsRes.ok) {
        const data = await logsRes.json();
        setActivity(data.map((l) => {
          let tone = "info";
          let message = `${l.action} on ${l.entityType}`;
          if (l.action.includes("APPROVED")) tone = "success";
          if (l.action.includes("REJECTED")) tone = "danger";
          if (l.action.includes("CONFLICT") || l.action.includes("OVERDUE")) tone = "warning";

          if (l.action === "MAINTENANCE_APPROVED") message = `Maintenance approved for ${l.entityType || "asset"}`;
          else if (l.action === "MAINTENANCE_REJECTED") message = `Maintenance rejected for ${l.entityType || "asset"}`;
          else if (l.action === "MAINTENANCE_REQUEST") message = "New maintenance request raised";
          else if (l.action === "ASSET_REGISTER") message = "Registered new asset";
          else if (l.action === "ASSET_ALLOCATE") message = "Allocated asset to employee";

          return {
            id: l.id,
            message,
            at: new Date(l.createdAt || Date.now()).toLocaleString(),
            tone,
            action: l.action,
            entityType: l.entityType,
            entityId: l.entityId,
            actor: "System" // We don't have the user name joined in the API, default to System or User
          };
        }));
      }
    } catch (e) {
      console.error("Failed fetching data from backend APIs", e);
    }
  };

  useEffect(() => {
    fetchData();
  }, [token]); // refetch when token changes

  const metrics = useMemo(() => ({
    available: assets.filter((asset) => asset.status === "Available").length,
    allocated: assets.filter((asset) => asset.status === "Allocated").length,
    maintenanceToday: maintenance.filter((item) => item.status !== "Resolved").length,
    activeBookings: bookings.filter((booking) => booking.status === "Upcoming" || booking.status === "Ongoing").length,
    pendingTransfers: seed.transfers.filter((transfer) => transfer.status === "Requested").length,
    upcomingReturns: allocations.filter((allocation) => allocation.expectedReturn).length,
    overdue: allocations.filter((allocation) => allocation.overdue)
  }), [assets, allocations, bookings, maintenance]);

  const actions = {
    async registerAsset(form) {
      const name = form.get("name");
      const category = form.get("category");
      const serial = form.get("serial");
      const location = form.get("location");
      const shared = form.get("shared") === "on";
      const acquisitionDate = form.get("acquisitionDate") || null;
      const acquisitionCost = form.get("acquisitionCost") ? parseFloat(form.get("acquisitionCost")) : null;
      const photoUrl = form.get("photoUrl") || null;

      const res = await authFetch("/api/assets", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name, category, serialNumber: serial, location, sharedBookable: shared, acquisitionDate, acquisitionCost, photoUrl })
      });
      if (res.ok) {
        await fetchData();
      }
    },
    async allocateAsset(form) {
      const assetId = Number(form.get("assetId"));
      const holder = form.get("holder");
      const expectedReturn = form.get("expectedReturn");

      const res = await authFetch("/api/allocations", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ assetId, holder, expectedReturnDate: expectedReturn })
      });
      if (res.ok) {
        await fetchData();
      } else {
        const err = await res.json();
        alert(err.message || "Failed to allocate asset");
      }
    },
    async returnAsset(allocationId, condition, notes) {
      const res = await authFetch(`/api/allocations/${allocationId}/return`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ condition, notes })
      });
      if (res.ok) {
        await fetchData();
      } else {
        const err = await res.json();
        alert(err.message || "Failed to return asset");
      }
    },
    async requestTransfer(form) {
      const assetId = Number(form.get("assetId"));
      const requestedTo = form.get("requestedTo");
      const reason = form.get("reason");
      const requestedBy = user?.name || "Mira Shah"; // current user

      const res = await authFetch("/api/transfers", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ assetId, requestedBy, requestedTo, reason })
      });
      if (res.ok) {
        await fetchData();
      } else {
        const err = await res.json();
        alert(err.message || "Failed to request transfer");
      }
    },
    async approveTransfer(transferId) {
      const res = await authFetch(`/api/transfers/${transferId}/approve`, { method: "POST" });
      if (res.ok) {
        await fetchData();
      } else {
        const err = await res.json();
        alert(err.message || "Failed to approve transfer");
      }
    },
    async rejectTransfer(transferId) {
      const res = await authFetch(`/api/transfers/${transferId}/reject`, { method: "POST" });
      if (res.ok) {
        await fetchData();
      } else {
        const err = await res.json();
        alert(err.message || "Failed to reject transfer");
      }
    },
    async createBooking(form) {
      const resource = form.get("resource");
      const starts = form.get("starts");
      const ends = form.get("ends");

      const res = await authFetch("/api/bookings", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ resource, owner: user?.name || "Mira Shah", startsAt: starts + ":00", endsAt: ends + ":00" })
      });
      if (res.ok) {
        await fetchData();
      } else {
        const err = await res.json();
        alert(err.message || "Failed to book resource");
      }
    },
    async raiseMaintenance(form) {
      const assetTag = form.get("asset");
      const issue = form.get("issue");
      const priority = form.get("priority").toUpperCase();

      const res = await authFetch("/api/maintenance-requests", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ assetTag, issue, priority })
      });
      if (res.ok) {
        await fetchData();
      } else {
        const err = await res.json();
        alert(err.message || "Failed to raise maintenance request");
      }
    },
    async advanceMaintenance(id) {
      const req = maintenance.find(item => item.id === id);
      if (!req) return;
      if (req.status === "Pending") {
        await authFetch(`/api/maintenance-requests/${id}/approve`, {
          method: "PATCH",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ approverId: user?.id || 1, notes: "Approved" })
        });
      } else if (req.status === "Approved") {
        await authFetch(`/api/maintenance-requests/${id}/assign-technician`, {
          method: "PATCH",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ technicianId: 3 }) // Dummy technician ID
        });
      } else if (req.status === "Assigned") {
        await authFetch(`/api/maintenance-requests/${id}/start`, { method: "PATCH" });
      } else if (req.status === "In Progress") {
        await authFetch(`/api/maintenance-requests/${id}/resolve`, { method: "PATCH" });
      }
      await fetchData();
    },
    async rejectMaintenance(id) {
      await authFetch(`/api/maintenance-requests/${id}/reject`, {
        method: "PATCH",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ approverId: user?.id || 1, notes: "Rejected" })
      });
      await fetchData();
    },
    async createAudit(form) {
      const name = form.get("name");
      const scope = form.get("scope");
      const startsOn = form.get("startsOn");
      const endsOn = form.get("endsOn");

      const res = await authFetch("/api/audit-cycles", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name, scope, startsOn, endsOn })
      });
      if (res.ok) {
        await fetchData();
      } else {
        const err = await res.json();
        alert(err.message || "Failed to create audit cycle");
      }
    },
    async recordAuditResult(auditId, assetId, assetTag, result, notes) {
      const res = await authFetch(`/api/audit-cycles/${auditId}/results`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ assetId, assetTag, auditorId: user?.id || 1, result, notes })
      });
      if (res.ok) {
        await fetchData();
      } else {
        const err = await res.json();
        alert(err.message || "Failed to record audit result");
      }
    },
    async closeAudit(auditId) {
      await authFetch(`/api/audit-cycles/${auditId}/close`, { method: "POST" });
      await fetchData();
    }
  };

  const pages = {
    Dashboard: <DashboardPage metrics={metrics} role={user?.role} activity={activity} />,
    Organization: <OrganizationPage />,
    Assets: <AssetsPage assets={assets} allocations={allocations} maintenance={maintenance} onRegister={actions.registerAsset} />,
    Allocations: <AllocationsPage 
      assets={assets} 
      allocations={allocations} 
      transfers={transfers}
      onAllocate={actions.allocateAsset} 
      onReturn={actions.returnAsset}
      onRequestTransfer={actions.requestTransfer}
      onApproveTransfer={actions.approveTransfer}
      onRejectTransfer={actions.rejectTransfer}
    />,
    Bookings: <BookingsPage bookings={bookings} assets={assets} onCreate={actions.createBooking} />,
    Maintenance: <MaintenancePage requests={maintenance} assets={assets} onRaise={actions.raiseMaintenance} onAdvance={actions.advanceMaintenance} onReject={actions.rejectMaintenance} />,
    Audits: <AuditsPage audits={audits} assets={assets} onCreate={actions.createAudit} onRecordResult={actions.recordAuditResult} onClose={actions.closeAudit} />,
    Reports: <ReportsPage assets={assets} bookings={bookings} maintenance={maintenance} />,
    Activity: <ActivityPage activity={activity} />
  };

  if (!token) {
    if (authView === 'register') {
      return <RegisterPage onNavigate={setAuthView} />;
    }
    return <LoginPage onNavigate={setAuthView} />;
  }

  return (
    <div className="app">
      <Sidebar page={currentPage} setPage={setPage} nav={nav || []} />
      <main className="workspace">
        <header className="topbar">
          <div>
            <p className="eyebrow">Enterprise Asset & Resource Management</p>
            <h1>{currentPage}</h1>
          </div>
          <div className="session">
            <ShieldCheck size={18} />
            <span style={{ fontSize: '14px', fontWeight: 500 }}>{user?.name} ({user?.role})</span>
            <button title="Sign out" onClick={() => logout()} style={{ border: 'none', background: 'transparent', cursor: 'pointer', padding: '4px' }}>
              <LogOut size={18} />
            </button>
          </div>
        </header>
        {pages[currentPage] || <DashboardPage metrics={metrics} role={user?.role} activity={activity} />}
      </main>
    </div>
  );
}
