import {
  BarChart3,
  Bell,
  Boxes,
  Building2,
  CalendarDays,
  ClipboardCheck,
  Gauge,
  LayoutDashboard,
  UserCog,
  Wrench
} from "lucide-react";

export const roleNavigation = {
  ADMIN: ["Dashboard", "Organization", "Assets", "Allocations", "Bookings", "Maintenance", "Audits", "Reports", "Activity"],
  ASSET_MANAGER: ["Dashboard", "Assets", "Allocations", "Bookings", "Maintenance", "Audits", "Reports", "Activity"],
  DEPARTMENT_HEAD: ["Dashboard", "Allocations", "Bookings", "Maintenance", "Audits", "Reports", "Activity"],
  EMPLOYEE: ["Dashboard", "Bookings", "Maintenance", "Activity"]
};

export const iconMap = {
  Dashboard: LayoutDashboard,
  Organization: Building2,
  Assets: Boxes,
  Allocations: UserCog,
  Bookings: CalendarDays,
  Maintenance: Wrench,
  Audits: ClipboardCheck,
  Reports: BarChart3,
  Activity: Bell,
  Brand: Gauge
};
