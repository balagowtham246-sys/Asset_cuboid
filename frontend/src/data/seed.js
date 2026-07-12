export const seed = {
  departments: [
    { name: "Operations", head: "Mira Shah", status: "Active" },
    { name: "IT Services", head: "Arun Menon", status: "Active" },
    { name: "Facilities", head: "Noor Khan", status: "Active" }
  ],
  categories: [
    { name: "Electronics", fields: "Warranty period, serial number" },
    { name: "Furniture", fields: "Material, condition" },
    { name: "Vehicles", fields: "Registration, service interval" }
  ],
  employees: [
    { name: "Mira Shah", email: "mira@assetflow.local", department: "Operations", role: "Department Head" },
    { name: "Arun Menon", email: "arun@assetflow.local", department: "IT Services", role: "Asset Manager" },
    { name: "Priya Iyer", email: "priya@assetflow.local", department: "Operations", role: "Employee" }
  ],
  assets: [
    { id: 1, tag: "AF-0001", name: "Dell Latitude 7440", category: "Electronics", serial: "DL-7440-91", location: "HQ Floor 4", status: "Allocated", shared: false, condition: "Good" },
    { id: 2, tag: "AF-0002", name: "Room B2", category: "Shared Space", serial: "ROOM-B2", location: "HQ Floor 2", status: "Available", shared: true, condition: "Good" },
    { id: 3, tag: "AF-0003", name: "Projector Epson X9", category: "Electronics", serial: "EP-X9-44", location: "Conference Store", status: "Available", shared: true, condition: "Fair" },
    { id: 4, tag: "AF-0004", name: "Forklift A", category: "Vehicles", serial: "FL-A-17", location: "Warehouse", status: "Under Maintenance", shared: true, condition: "Damaged" }
  ],
  allocations: [
    { id: 1, assetTag: "AF-0001", holder: "Priya Iyer", expectedReturn: "2026-07-08", overdue: true },
    { id: 2, assetTag: "AF-0005", holder: "Facilities", expectedReturn: "2026-07-18", overdue: false }
  ],
  transfers: [
    { id: 1, assetTag: "AF-0001", requestedBy: "Raj Singh", status: "Requested" }
  ],
  bookings: [
    { id: 1, resource: "Room B2", owner: "Mira Shah", starts: "2026-07-12T09:00", ends: "2026-07-12T10:00", status: "Upcoming" },
    { id: 2, resource: "Projector Epson X9", owner: "Priya Iyer", starts: "2026-07-12T13:00", ends: "2026-07-12T15:00", status: "Upcoming" }
  ],
  maintenance: [
    { id: 1, asset: "AF-0004", issue: "Hydraulic leak detected during morning inspection", priority: "Critical", status: "Approved" },
    { id: 2, asset: "AF-0003", issue: "Projector lamp flickers after 20 minutes", priority: "Medium", status: "Pending" }
  ],
  audits: [
    {
      id: 1,
      name: "Q3 IT Services Audit",
      status: "Active",
      locked: false,
      results: [
        { asset: "AF-0001", auditor: "Arun Menon", result: "Verified" },
        { asset: "AF-0004", auditor: "Arun Menon", result: "Damaged" }
      ]
    }
  ],
  activity: [
    { id: 1, message: "Overdue return alert generated for AF-0001", at: "8 min ago", tone: "warning" },
    { id: 2, message: "Maintenance approved for AF-0004", at: "28 min ago", tone: "info" },
    { id: 3, message: "Booking confirmed for Room B2", at: "1 hr ago", tone: "success" }
  ]
};
