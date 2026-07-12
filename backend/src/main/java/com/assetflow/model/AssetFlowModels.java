package com.assetflow.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class AssetFlowModels {
  private AssetFlowModels() {}

  public enum Role { ADMIN, ASSET_MANAGER, DEPARTMENT_HEAD, EMPLOYEE }
  public enum EmployeeStatus { ACTIVE, INACTIVE }
  public enum AssetStatus { AVAILABLE, ALLOCATED, RESERVED, UNDER_MAINTENANCE, LOST, RETIRED, DISPOSED }
  public enum AllocationStatus { ACTIVE, RETURNED, TRANSFERRED, CANCELLED }
  public enum BookingStatus { UPCOMING, ONGOING, COMPLETED, CANCELLED }
  public enum MaintenancePriority { LOW, MEDIUM, HIGH, CRITICAL }
  public enum MaintenanceStatus { PENDING, APPROVED, REJECTED, TECHNICIAN_ASSIGNED, IN_PROGRESS, RESOLVED }
  public enum AuditStatus { DRAFT, ACTIVE, CLOSED }
  public enum AuditResultStatus { VERIFIED, MISSING, DAMAGED }

  public record Department(long id, String name, Long headEmployeeId, Long parentDepartmentId, String status) {}
  public record DepartmentRequest(@NotBlank String name, Long headEmployeeId, Long parentDepartmentId, String status) {}
  
  public record AssetCategory(long id, String name, String optionalFields) {}
  public record AssetCategoryRequest(@NotBlank String name, String optionalFields) {}

  public record Employee(long id, String name, String email, Long departmentId, Role role, EmployeeStatus status) {}
  public record SignupRequest(@NotBlank String name, @Email String email, @NotBlank String password) {}
  public record LoginRequest(@Email String email, @NotBlank String password) {}
  public record PromoteRequest(@NotNull Role role) {}
  public record LoginResponse(String token, Employee employee, List<String> sidebar) {}

  public record Asset(long id, String assetTag, String name, String category, String serialNumber, String location,
                      AssetStatus status, boolean sharedBookable, String condition, LocalDate acquisitionDate,
                      Double acquisitionCost, String photoUrl) {}
  public record RegisterAssetRequest(@NotBlank String name, @NotBlank String category, String serialNumber,
                                     String location, boolean sharedBookable, LocalDate acquisitionDate,
                                     Double acquisitionCost, String photoUrl) {}

  public record Allocation(long id, long assetId, String assetTag, String holder, LocalDate expectedReturnDate,
                           AllocationStatus status, String checkInNotes) {}
  public record AllocateAssetRequest(@NotNull Long assetId, @NotBlank String holder, LocalDate expectedReturnDate) {}
  public record ReturnAssetRequest(@NotBlank String condition, String notes) {}
  public record TransferRequest(long id, long assetId, String requestedBy, String requestedTo, String status, String reason) {}
  public record CreateTransferRequest(@NotNull Long assetId, @NotBlank String requestedBy, @NotBlank String requestedTo, String reason) {}

  public record Booking(long id, String resource, String owner, LocalDateTime startsAt, LocalDateTime endsAt, BookingStatus status) {}
  public record BookingRequest(@NotBlank String resource, @NotBlank String owner, @NotNull LocalDateTime startsAt,
                               @NotNull LocalDateTime endsAt) {}

  public record MaintenanceRequest(long id, String assetTag, String issue, MaintenancePriority priority,
                                   MaintenanceStatus status, Long approverId, Long technicianId, Instant createdAt) {}
  public record CreateMaintenanceRequest(@NotBlank String assetTag, @NotBlank String issue,
                                         @NotNull MaintenancePriority priority) {}
  public record DecisionRequest(Long approverId, String notes) {}
  public record AssignTechnicianRequest(@NotNull Long technicianId) {}

  public record AuditCycle(long id, String name, String scope, LocalDate startsOn, LocalDate endsOn,
                           AuditStatus status, List<Long> auditorIds, List<AuditResult> results) {}
  public record CreateAuditCycle(@NotBlank String name, @NotBlank String scope, @NotNull LocalDate startsOn,
                                 @NotNull LocalDate endsOn) {}
  public record AuditResult(long assetId, String assetTag, long auditorId, AuditResultStatus result, String notes, boolean locked) {}

  public record Notification(long id, long recipientEmployeeId, String type, String title, String body, boolean read, Instant createdAt) {}
  public record ActivityLog(long id, Long actorEmployeeId, String action, String entityType, Long entityId, Instant createdAt) {}
  public record EventRequest(long recipientEmployeeId, String type, String title, String body, Long actorEmployeeId,
                             String entityType, Long entityId) {}
}
