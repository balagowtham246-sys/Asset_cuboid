# AssetFlow Development Plan

## System Overview

AssetFlow is an ERP-style asset and shared-resource management platform. It tracks physical assets from registration through disposal, supports conflict-safe allocations and time-slot resource bookings, routes maintenance through approval, runs structured audit cycles, and exposes role-aware dashboards, notifications, reports, and activity logs.

The application is intentionally scoped away from purchasing, invoicing, and accounting. Acquisition cost is retained only for ranking and operational reporting.

## Core Modules

1. User and role management
   - Employee-only signup.
   - Admin-only role promotion from the employee directory.
   - Department hierarchy and employee status.
2. Asset lifecycle management
   - Asset registration with generated tags such as `AF-0001`.
   - Lifecycle states: `AVAILABLE`, `ALLOCATED`, `RESERVED`, `UNDER_MAINTENANCE`, `LOST`, `RETIRED`, `DISPOSED`.
   - Allocation, transfer, return, and status history.
3. Resource booking
   - Shared/bookable assets and resources.
   - Calendar-oriented time slots.
   - Overlap prevention where `new.start < existing.end AND new.end > existing.start`.
4. Maintenance management
   - Employee issue submission.
   - Asset Manager approval before repair starts.
   - Status transitions from pending to resolved with asset state synchronization.
5. Audit management
   - Scheduled audit cycles by department or location.
   - Assigned auditors.
   - Per-asset verification results and discrepancy reports.
   - Cycle closure locks results and updates affected asset states.
6. Reports, notifications, and activity logs
   - KPI snapshots, overdue returns, upcoming bookings, maintenance frequency, utilization, booking heatmaps, and exportable reports.
   - Notifications for assignment, booking, transfer, maintenance, overdue, and audit discrepancy events.

## Microservice Decomposition

### User Role Service

Owns employees, departments, roles, permissions, login/signup, JWT issuance, role promotion, account status, and department hierarchy.

Key APIs:
- `POST /api/auth/signup`
- `POST /api/auth/login`
- `GET /api/employees`
- `PATCH /api/employees/{id}/role`
- `GET /api/permissions/sidebar`

### Asset Service

Owns categories, assets, lifecycle state, allocations, transfers, returns, conflict logs, and asset history.

Key APIs:
- `POST /api/assets`
- `GET /api/assets`
- `POST /api/assets/{id}/allocations`
- `POST /api/transfers`
- `PATCH /api/allocations/{id}/return`
- `GET /api/assets/{id}/history`

### Booking Service

Owns shared-resource bookings, calendar feeds, overlap validation, cancellation, and rescheduling.

Key APIs:
- `POST /api/bookings`
- `GET /api/resources/{id}/bookings`
- `PATCH /api/bookings/{id}/cancel`
- `PATCH /api/bookings/{id}/reschedule`

### Maintenance Service

Owns maintenance requests, approval workflow, technician assignment, repair progress, and maintenance history.

Key APIs:
- `POST /api/maintenance-requests`
- `PATCH /api/maintenance-requests/{id}/approve`
- `PATCH /api/maintenance-requests/{id}/reject`
- `PATCH /api/maintenance-requests/{id}/assign-technician`
- `PATCH /api/maintenance-requests/{id}/resolve`

### Audit Service

Owns audit cycles, auditor assignments, verification results, discrepancy generation, and locked cycle closure.

Key APIs:
- `POST /api/audit-cycles`
- `POST /api/audit-cycles/{id}/auditors`
- `POST /api/audit-cycles/{id}/results`
- `POST /api/audit-cycles/{id}/close`
- `GET /api/audit-cycles/{id}/discrepancies`

### Notification Service

Owns notifications, reminder scheduling, overdue alerts, and immutable activity logs. It consumes domain events from the other services.

Key APIs:
- `GET /api/notifications`
- `PATCH /api/notifications/{id}/read`
- `GET /api/activity-logs`

## Data Flow

1. Employees self-register as `EMPLOYEE`.
2. Admin configures departments and categories, then promotes employees.
3. Asset Manager registers assets. The Asset Service assigns the asset tag and starts status as `AVAILABLE`.
4. Allocation requests check active allocations. Conflicts create conflict logs and return current holder details.
5. Bookings check active non-cancelled slots. Adjacent time slots are permitted, overlapping slots are rejected.
6. Maintenance approval publishes an asset status update to `UNDER_MAINTENANCE`; resolution publishes status back to `AVAILABLE` unless the asset was retired, lost, or disposed by another approved workflow.
7. Audit closure locks all cycle records, creates discrepancies for missing or damaged results, and publishes status changes for confirmed missing assets.
8. Notification Service listens to domain events and produces notifications, reminders, overdue alerts, and activity log entries.

## Security Architecture

- Authentication: email and password login with JWT access tokens.
- Password storage: BCrypt hashes only.
- Authorization: method and route-level RBAC using Spring Security.
- Signup: always creates `EMPLOYEE`; no role selection.
- Role promotion: Admin-only endpoint in the employee directory.
- Input validation: Jakarta Bean Validation at controllers and DTO boundaries.
- SQL injection protection: JPA repositories and parameterized queries only.
- XSS mitigation: frontend escaping through React, strict validation on free-text fields, and content security headers.
- Sensitive fields: passwords never returned; audit/event logs are append-only.
- Transport: HTTPS is expected behind the gateway/load balancer.

## Database Design Approach

The schema is normalized around operational entities: departments, employees, roles, permissions, categories, assets, allocations, transfers, bookings, maintenance requests, audit cycles, discrepancies, notifications, and activity logs.

Indexes prioritize:
- Unique identity lookup (`email`, `asset_tag`, `serial_number`).
- Conflict checks (`asset_id`, active allocation status).
- Booking overlap checks (`resource_asset_id`, `starts_at`, `ends_at`, active statuses).
- Dashboard queries (`status`, expected return dates, maintenance status, booking status).
- Audit and reporting joins (`department_id`, `category_id`, `created_at`).

## Frontend Structure

The React SPA uses a role-aware shell:

- `App`: auth state, route selection, and layout.
- `Sidebar`: dynamic navigation based on role permissions.
- `Dashboard`: KPI cards, overdue returns, quick actions, notifications.
- `OrganizationSetup`: Admin tabs for departments, categories, and employees.
- `Assets`: registration, filters, lifecycle status, history summary.
- `Allocations`: conflict-safe allocation, transfer request, return flow.
- `Bookings`: resource calendar, validation feedback, cancel/reschedule affordances.
- `Maintenance`: request submission and approval/progress tracking.
- `Audits`: cycle creation, auditor assignment, verification results, discrepancy closure.
- `Reports`: exportable analytics cards and report tables.
- `Activity`: notification and log feed.

## Development Timeline

1. Architecture and schema: domain design, DDL, indexes, and state rules.
2. User Role Service: auth, employees, departments, RBAC, JWT.
3. Asset Service: categories, assets, lifecycle, allocation, transfer, return.
4. Booking Service: resource calendar and overlap checks.
5. Maintenance Service: approval workflow and asset status integration.
6. Audit Service: cycle lifecycle, verification, discrepancy generation.
7. Notification Service: event consumers, reminder jobs, activity logs.
8. Frontend SPA: auth shell, role-aware navigation, workflow screens, responsive polish.
9. Integration: gateway/CORS, endpoint wiring, JWT propagation, smoke tests.

## Integration Points

- Gateway forwards authenticated requests to services.
- Services share JWT verification rules and role claims.
- Domain events are represented as JSON payloads and can be delivered through REST callbacks for the POC or a message broker such as RabbitMQ/Kafka in production.
- MySQL is the system of record.
- Reports read from transactional tables initially; high-volume deployments should add read models or materialized report tables.
