CREATE DATABASE IF NOT EXISTS assetflow CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE assetflow;

CREATE TABLE roles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(40) NOT NULL UNIQUE,
  name VARCHAR(80) NOT NULL
);

CREATE TABLE permissions (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  code VARCHAR(80) NOT NULL UNIQUE,
  description VARCHAR(255) NOT NULL
);

CREATE TABLE role_permissions (
  role_id BIGINT NOT NULL,
  permission_id BIGINT NOT NULL,
  PRIMARY KEY (role_id, permission_id),
  CONSTRAINT fk_role_permissions_role FOREIGN KEY (role_id) REFERENCES roles(id),
  CONSTRAINT fk_role_permissions_permission FOREIGN KEY (permission_id) REFERENCES permissions(id)
);

CREATE TABLE departments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL UNIQUE,
  parent_department_id BIGINT NULL,
  head_employee_id BIGINT NULL,
  status ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_department_parent FOREIGN KEY (parent_department_id) REFERENCES departments(id)
);

CREATE TABLE employees (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL,
  email VARCHAR(180) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  department_id BIGINT NULL,
  role_id BIGINT NOT NULL,
  status ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_employee_department FOREIGN KEY (department_id) REFERENCES departments(id),
  CONSTRAINT fk_employee_role FOREIGN KEY (role_id) REFERENCES roles(id),
  INDEX idx_employees_department (department_id),
  INDEX idx_employees_role (role_id)
);

ALTER TABLE departments
  ADD CONSTRAINT fk_department_head FOREIGN KEY (head_employee_id) REFERENCES employees(id);

CREATE TABLE asset_categories (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(120) NOT NULL UNIQUE,
  description VARCHAR(255) NULL,
  category_fields JSON NULL,
  status ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE assets (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  asset_tag VARCHAR(40) NOT NULL UNIQUE,
  name VARCHAR(160) NOT NULL,
  category_id BIGINT NOT NULL,
  serial_number VARCHAR(120) NULL UNIQUE,
  acquisition_date DATE NULL,
  acquisition_cost DECIMAL(14,2) NULL,
  condition_label ENUM('NEW','GOOD','FAIR','DAMAGED','UNUSABLE') NOT NULL DEFAULT 'GOOD',
  location VARCHAR(160) NULL,
  owning_department_id BIGINT NULL,
  status ENUM('AVAILABLE','ALLOCATED','RESERVED','UNDER_MAINTENANCE','LOST','RETIRED','DISPOSED') NOT NULL DEFAULT 'AVAILABLE',
  shared_bookable BOOLEAN NOT NULL DEFAULT FALSE,
  photo_url VARCHAR(500) NULL,
  document_url VARCHAR(500) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_asset_category FOREIGN KEY (category_id) REFERENCES asset_categories(id),
  CONSTRAINT fk_asset_department FOREIGN KEY (owning_department_id) REFERENCES departments(id),
  INDEX idx_assets_status (status),
  INDEX idx_assets_category_status (category_id, status),
  INDEX idx_assets_department (owning_department_id),
  INDEX idx_assets_location (location)
);

CREATE TABLE asset_status_history (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  asset_id BIGINT NOT NULL,
  from_status VARCHAR(40) NULL,
  to_status VARCHAR(40) NOT NULL,
  reason VARCHAR(255) NULL,
  changed_by_employee_id BIGINT NOT NULL,
  changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_status_history_asset FOREIGN KEY (asset_id) REFERENCES assets(id),
  CONSTRAINT fk_status_history_employee FOREIGN KEY (changed_by_employee_id) REFERENCES employees(id),
  INDEX idx_status_history_asset (asset_id, changed_at)
);

CREATE TABLE asset_allocations (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  asset_id BIGINT NOT NULL,
  allocated_to_employee_id BIGINT NULL,
  allocated_to_department_id BIGINT NULL,
  allocated_by_employee_id BIGINT NOT NULL,
  expected_return_date DATE NULL,
  returned_at TIMESTAMP NULL,
  check_in_condition ENUM('NEW','GOOD','FAIR','DAMAGED','UNUSABLE') NULL,
  check_in_notes VARCHAR(1000) NULL,
  status ENUM('ACTIVE','RETURNED','TRANSFERRED','CANCELLED') NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT ck_allocation_target CHECK (
    (allocated_to_employee_id IS NOT NULL AND allocated_to_department_id IS NULL)
    OR (allocated_to_employee_id IS NULL AND allocated_to_department_id IS NOT NULL)
  ),
  CONSTRAINT fk_allocation_asset FOREIGN KEY (asset_id) REFERENCES assets(id),
  CONSTRAINT fk_allocation_employee FOREIGN KEY (allocated_to_employee_id) REFERENCES employees(id),
  CONSTRAINT fk_allocation_department FOREIGN KEY (allocated_to_department_id) REFERENCES departments(id),
  CONSTRAINT fk_allocation_by FOREIGN KEY (allocated_by_employee_id) REFERENCES employees(id),
  INDEX idx_allocations_active_asset (asset_id, status),
  INDEX idx_allocations_expected_return (expected_return_date, status),
  INDEX idx_allocations_employee (allocated_to_employee_id, status),
  INDEX idx_allocations_department (allocated_to_department_id, status)
);

CREATE TABLE allocation_conflicts (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  asset_id BIGINT NOT NULL,
  requested_by_employee_id BIGINT NOT NULL,
  current_allocation_id BIGINT NOT NULL,
  message VARCHAR(500) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_conflict_asset FOREIGN KEY (asset_id) REFERENCES assets(id),
  CONSTRAINT fk_conflict_requester FOREIGN KEY (requested_by_employee_id) REFERENCES employees(id),
  CONSTRAINT fk_conflict_allocation FOREIGN KEY (current_allocation_id) REFERENCES asset_allocations(id),
  INDEX idx_conflicts_asset_created (asset_id, created_at)
);

CREATE TABLE transfer_requests (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  asset_id BIGINT NOT NULL,
  from_allocation_id BIGINT NOT NULL,
  requested_by_employee_id BIGINT NOT NULL,
  requested_to_employee_id BIGINT NULL,
  requested_to_department_id BIGINT NULL,
  approved_by_employee_id BIGINT NULL,
  status ENUM('REQUESTED','APPROVED','REJECTED','CANCELLED') NOT NULL DEFAULT 'REQUESTED',
  reason VARCHAR(500) NULL,
  decision_notes VARCHAR(500) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  decided_at TIMESTAMP NULL,
  CONSTRAINT ck_transfer_target CHECK (
    (requested_to_employee_id IS NOT NULL AND requested_to_department_id IS NULL)
    OR (requested_to_employee_id IS NULL AND requested_to_department_id IS NOT NULL)
  ),
  CONSTRAINT fk_transfer_asset FOREIGN KEY (asset_id) REFERENCES assets(id),
  CONSTRAINT fk_transfer_from FOREIGN KEY (from_allocation_id) REFERENCES asset_allocations(id),
  CONSTRAINT fk_transfer_requester FOREIGN KEY (requested_by_employee_id) REFERENCES employees(id),
  CONSTRAINT fk_transfer_employee FOREIGN KEY (requested_to_employee_id) REFERENCES employees(id),
  CONSTRAINT fk_transfer_department FOREIGN KEY (requested_to_department_id) REFERENCES departments(id),
  CONSTRAINT fk_transfer_approver FOREIGN KEY (approved_by_employee_id) REFERENCES employees(id),
  INDEX idx_transfer_status (status),
  INDEX idx_transfer_asset (asset_id, status)
);

CREATE TABLE resource_bookings (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  resource_asset_id BIGINT NOT NULL,
  booked_by_employee_id BIGINT NOT NULL,
  department_id BIGINT NULL,
  title VARCHAR(160) NOT NULL,
  starts_at DATETIME NOT NULL,
  ends_at DATETIME NOT NULL,
  status ENUM('UPCOMING','ONGOING','COMPLETED','CANCELLED') NOT NULL DEFAULT 'UPCOMING',
  reminder_sent BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT ck_booking_time CHECK (starts_at < ends_at),
  CONSTRAINT fk_booking_asset FOREIGN KEY (resource_asset_id) REFERENCES assets(id),
  CONSTRAINT fk_booking_employee FOREIGN KEY (booked_by_employee_id) REFERENCES employees(id),
  CONSTRAINT fk_booking_department FOREIGN KEY (department_id) REFERENCES departments(id),
  INDEX idx_booking_overlap (resource_asset_id, starts_at, ends_at, status),
  INDEX idx_booking_employee (booked_by_employee_id, starts_at),
  INDEX idx_booking_status (status, starts_at)
);

CREATE TABLE maintenance_requests (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  asset_id BIGINT NOT NULL,
  requested_by_employee_id BIGINT NOT NULL,
  approved_by_employee_id BIGINT NULL,
  technician_employee_id BIGINT NULL,
  issue_description VARCHAR(1200) NOT NULL,
  priority ENUM('LOW','MEDIUM','HIGH','CRITICAL') NOT NULL DEFAULT 'MEDIUM',
  photo_url VARCHAR(500) NULL,
  status ENUM('PENDING','APPROVED','REJECTED','TECHNICIAN_ASSIGNED','IN_PROGRESS','RESOLVED') NOT NULL DEFAULT 'PENDING',
  resolution_notes VARCHAR(1200) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  approved_at TIMESTAMP NULL,
  resolved_at TIMESTAMP NULL,
  CONSTRAINT fk_maintenance_asset FOREIGN KEY (asset_id) REFERENCES assets(id),
  CONSTRAINT fk_maintenance_requester FOREIGN KEY (requested_by_employee_id) REFERENCES employees(id),
  CONSTRAINT fk_maintenance_approver FOREIGN KEY (approved_by_employee_id) REFERENCES employees(id),
  CONSTRAINT fk_maintenance_technician FOREIGN KEY (technician_employee_id) REFERENCES employees(id),
  INDEX idx_maintenance_asset (asset_id, status),
  INDEX idx_maintenance_status_created (status, created_at),
  INDEX idx_maintenance_priority (priority, status)
);

CREATE TABLE audit_cycles (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(160) NOT NULL,
  scope_department_id BIGINT NULL,
  scope_location VARCHAR(160) NULL,
  starts_on DATE NOT NULL,
  ends_on DATE NOT NULL,
  status ENUM('DRAFT','ACTIVE','CLOSED') NOT NULL DEFAULT 'DRAFT',
  created_by_employee_id BIGINT NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  closed_at TIMESTAMP NULL,
  CONSTRAINT ck_audit_scope CHECK (scope_department_id IS NOT NULL OR scope_location IS NOT NULL),
  CONSTRAINT ck_audit_dates CHECK (starts_on <= ends_on),
  CONSTRAINT fk_audit_department FOREIGN KEY (scope_department_id) REFERENCES departments(id),
  CONSTRAINT fk_audit_creator FOREIGN KEY (created_by_employee_id) REFERENCES employees(id),
  INDEX idx_audit_status_dates (status, starts_on, ends_on)
);

CREATE TABLE audit_cycle_auditors (
  audit_cycle_id BIGINT NOT NULL,
  auditor_employee_id BIGINT NOT NULL,
  PRIMARY KEY (audit_cycle_id, auditor_employee_id),
  CONSTRAINT fk_audit_auditor_cycle FOREIGN KEY (audit_cycle_id) REFERENCES audit_cycles(id),
  CONSTRAINT fk_audit_auditor_employee FOREIGN KEY (auditor_employee_id) REFERENCES employees(id)
);

CREATE TABLE audit_results (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  audit_cycle_id BIGINT NOT NULL,
  asset_id BIGINT NOT NULL,
  auditor_employee_id BIGINT NOT NULL,
  result ENUM('VERIFIED','MISSING','DAMAGED') NOT NULL,
  notes VARCHAR(1000) NULL,
  verified_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  locked BOOLEAN NOT NULL DEFAULT FALSE,
  CONSTRAINT fk_audit_result_cycle FOREIGN KEY (audit_cycle_id) REFERENCES audit_cycles(id),
  CONSTRAINT fk_audit_result_asset FOREIGN KEY (asset_id) REFERENCES assets(id),
  CONSTRAINT fk_audit_result_auditor FOREIGN KEY (auditor_employee_id) REFERENCES employees(id),
  UNIQUE KEY uk_audit_cycle_asset (audit_cycle_id, asset_id),
  INDEX idx_audit_result_flags (audit_cycle_id, result)
);

CREATE TABLE audit_discrepancies (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  audit_cycle_id BIGINT NOT NULL,
  asset_id BIGINT NOT NULL,
  result_id BIGINT NOT NULL,
  discrepancy_type ENUM('MISSING','DAMAGED') NOT NULL,
  status ENUM('OPEN','IN_REVIEW','RESOLVED') NOT NULL DEFAULT 'OPEN',
  resolution_notes VARCHAR(1000) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  resolved_at TIMESTAMP NULL,
  CONSTRAINT fk_discrepancy_cycle FOREIGN KEY (audit_cycle_id) REFERENCES audit_cycles(id),
  CONSTRAINT fk_discrepancy_asset FOREIGN KEY (asset_id) REFERENCES assets(id),
  CONSTRAINT fk_discrepancy_result FOREIGN KEY (result_id) REFERENCES audit_results(id),
  INDEX idx_discrepancy_status (status),
  INDEX idx_discrepancy_cycle (audit_cycle_id)
);

CREATE TABLE notifications (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  recipient_employee_id BIGINT NOT NULL,
  type ENUM('ASSET_ASSIGNED','MAINTENANCE_APPROVED','MAINTENANCE_REJECTED','BOOKING_CONFIRMED','BOOKING_CANCELLED','BOOKING_REMINDER','TRANSFER_APPROVED','OVERDUE_RETURN_ALERT','AUDIT_DISCREPANCY_FLAGGED') NOT NULL,
  title VARCHAR(160) NOT NULL,
  body VARCHAR(1000) NOT NULL,
  read_at TIMESTAMP NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_notification_employee FOREIGN KEY (recipient_employee_id) REFERENCES employees(id),
  INDEX idx_notifications_recipient_read (recipient_employee_id, read_at, created_at)
);

CREATE TABLE activity_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  actor_employee_id BIGINT NULL,
  action VARCHAR(120) NOT NULL,
  entity_type VARCHAR(80) NOT NULL,
  entity_id BIGINT NULL,
  details JSON NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_activity_actor FOREIGN KEY (actor_employee_id) REFERENCES employees(id),
  INDEX idx_activity_entity (entity_type, entity_id),
  INDEX idx_activity_created (created_at)
);

INSERT INTO roles (code, name) VALUES
  ('ADMIN', 'Admin'),
  ('ASSET_MANAGER', 'Asset Manager'),
  ('DEPARTMENT_HEAD', 'Department Head'),
  ('EMPLOYEE', 'Employee');

INSERT INTO permissions (code, description) VALUES
  ('ORG_SETUP_MANAGE', 'Manage departments, categories, and employee role assignment'),
  ('ASSET_REGISTER', 'Register and update assets'),
  ('ASSET_ALLOCATE', 'Allocate, transfer, and return assets'),
  ('RESOURCE_BOOK', 'Book shared resources'),
  ('MAINTENANCE_REQUEST', 'Raise maintenance requests'),
  ('MAINTENANCE_APPROVE', 'Approve and progress maintenance requests'),
  ('AUDIT_MANAGE', 'Create and close audit cycles'),
  ('AUDIT_VERIFY', 'Verify assets during audit cycles'),
  ('REPORTS_VIEW', 'View reports and analytics'),
  ('NOTIFICATIONS_VIEW', 'View notifications and activity logs');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p
WHERE r.code = 'ADMIN';

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p
WHERE r.code = 'ASSET_MANAGER'
  AND p.code IN ('ASSET_REGISTER','ASSET_ALLOCATE','RESOURCE_BOOK','MAINTENANCE_REQUEST','MAINTENANCE_APPROVE','AUDIT_VERIFY','REPORTS_VIEW','NOTIFICATIONS_VIEW');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p
WHERE r.code = 'DEPARTMENT_HEAD'
  AND p.code IN ('ASSET_ALLOCATE','RESOURCE_BOOK','MAINTENANCE_REQUEST','AUDIT_VERIFY','REPORTS_VIEW','NOTIFICATIONS_VIEW');

INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id FROM roles r JOIN permissions p
WHERE r.code = 'EMPLOYEE'
  AND p.code IN ('RESOURCE_BOOK','MAINTENANCE_REQUEST','NOTIFICATIONS_VIEW');
