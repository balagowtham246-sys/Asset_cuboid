package com.assetflow.config;

import com.assetflow.entity.*;
import com.assetflow.model.AssetFlowModels.*;
import com.assetflow.repository.*;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSeeder implements CommandLineRunner {
  private final EmployeeRepository employeeRepository;
  private final AssetRepository assetRepository;
  private final AllocationRepository allocationRepository;
  private final BookingRepository bookingRepository;
  private final MaintenanceRepository maintenanceRepository;
  private final AuditCycleRepository auditCycleRepository;
  private final ActivityLogRepository activityLogRepository;
  private final NotificationRepository notificationRepository;
  private final DepartmentRepository departmentRepository;
  private final AssetCategoryRepository assetCategoryRepository;
  private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

  public DatabaseSeeder(
      EmployeeRepository employeeRepository,
      DepartmentRepository departmentRepository,
      AssetCategoryRepository assetCategoryRepository,
      AssetRepository assetRepository,
      AllocationRepository allocationRepository,
      BookingRepository bookingRepository,
      MaintenanceRepository maintenanceRepository,
      AuditCycleRepository auditCycleRepository,
      ActivityLogRepository activityLogRepository,
      NotificationRepository notificationRepository) {
    this.employeeRepository = employeeRepository;
    this.departmentRepository = departmentRepository;
    this.assetCategoryRepository = assetCategoryRepository;
    this.assetRepository = assetRepository;
    this.allocationRepository = allocationRepository;
    this.bookingRepository = bookingRepository;
    this.maintenanceRepository = maintenanceRepository;
    this.auditCycleRepository = auditCycleRepository;
    this.activityLogRepository = activityLogRepository;
    this.notificationRepository = notificationRepository;
  }

  @Override
  public void run(String... args) throws Exception {
    if (employeeRepository.count() > 0) {
      return; // Already seeded
    }

    // 1. Seed Departments
    DepartmentEntity it = new DepartmentEntity(null, "IT Services", null, null, "ACTIVE");
    DepartmentEntity hr = new DepartmentEntity(null, "Human Resources", null, null, "ACTIVE");
    it = departmentRepository.save(it);
    hr = departmentRepository.save(hr);

    // 2. Seed Asset Categories
    AssetCategoryEntity elec = new AssetCategoryEntity(null, "Electronics", "Warranty Period, OS");
    AssetCategoryEntity furn = new AssetCategoryEntity(null, "Furniture", "Material");
    AssetCategoryEntity veh = new AssetCategoryEntity(null, "Vehicles", "License Plate, Insurance Date");
    AssetCategoryEntity space = new AssetCategoryEntity(null, "Shared Space", "Capacity");
    assetCategoryRepository.save(elec);
    assetCategoryRepository.save(furn);
    assetCategoryRepository.save(veh);
    assetCategoryRepository.save(space);

    // 3. Seed Employees
    EmployeeEntity admin = new EmployeeEntity(null, "System Admin", "admin@assetflow.local", encoder.encode("Admin@123"), null, Role.ADMIN, EmployeeStatus.ACTIVE);
    EmployeeEntity mira = new EmployeeEntity(null, "Mira Shah", "mira@assetflow.local", encoder.encode("User@123"), hr.getId(), Role.DEPARTMENT_HEAD, EmployeeStatus.ACTIVE);
    EmployeeEntity arun = new EmployeeEntity(null, "Arun Menon", "arun@assetflow.local", encoder.encode("User@123"), it.getId(), Role.ASSET_MANAGER, EmployeeStatus.ACTIVE);
    EmployeeEntity priya = new EmployeeEntity(null, "Priya Iyer", "priya@assetflow.local", encoder.encode("User@123"), hr.getId(), Role.EMPLOYEE, EmployeeStatus.ACTIVE);

    admin = employeeRepository.save(admin);
    mira = employeeRepository.save(mira);
    arun = employeeRepository.save(arun);
    priya = employeeRepository.save(priya);
    
    // Set Department Heads
    it.setHeadEmployeeId(arun.getId());
    hr.setHeadEmployeeId(mira.getId());
    departmentRepository.save(it);
    departmentRepository.save(hr);

    // 2. Seed Assets
    AssetEntity dell = new AssetEntity(null, "AF-0001", "Dell Latitude 7440", "Electronics", "DL-7440-91", "HQ Floor 4", AssetStatus.ALLOCATED, false, "Good", LocalDate.now().minusDays(365), 1200.0, null);
    AssetEntity room = new AssetEntity(null, "AF-0002", "Room B2", "Shared Space", "ROOM-B2", "HQ Floor 2", AssetStatus.AVAILABLE, true, "Good", LocalDate.now().minusYears(2), 0.0, null);
    AssetEntity proj = new AssetEntity(null, "AF-0003", "Projector Epson X9", "Electronics", "EP-X9-44", "Conference Store", AssetStatus.AVAILABLE, true, "Fair", LocalDate.now().minusMonths(6), 400.0, null);
    AssetEntity forklift = new AssetEntity(null, "AF-0004", "Forklift A", "Vehicles", "FL-A-17", "Warehouse", AssetStatus.UNDER_MAINTENANCE, true, "Damaged", LocalDate.now().minusYears(5), 25000.0, null);

    dell = assetRepository.save(dell);
    room = assetRepository.save(room);
    proj = assetRepository.save(proj);
    forklift = assetRepository.save(forklift);

    // 3. Seed Allocations
    AllocationEntity alloc1 = new AllocationEntity(null, dell.getId(), dell.getAssetTag(), priya.getName(), LocalDate.now().minusDays(4), AllocationStatus.ACTIVE, null);
    allocationRepository.save(alloc1);

    // 4. Seed Bookings
    BookingEntity booking1 = new BookingEntity(null, "Room B2", mira.getName(), LocalDateTime.now().withHour(9).withMinute(0), LocalDateTime.now().withHour(10).withMinute(0), BookingStatus.UPCOMING);
    BookingEntity booking2 = new BookingEntity(null, "Projector Epson X9", priya.getName(), LocalDateTime.now().withHour(13).withMinute(0), LocalDateTime.now().withHour(15).withMinute(0), BookingStatus.UPCOMING);

    bookingRepository.save(booking1);
    bookingRepository.save(booking2);

    // 5. Seed Maintenance
    MaintenanceEntity maint1 = new MaintenanceEntity(null, "AF-0004", "Hydraulic leak detected during morning inspection", MaintenancePriority.CRITICAL, MaintenanceStatus.APPROVED, admin.getId(), null, Instant.now());
    MaintenanceEntity maint2 = new MaintenanceEntity(null, "AF-0003", "Projector lamp flickers after 20 minutes", MaintenancePriority.MEDIUM, MaintenanceStatus.PENDING, null, null, Instant.now());

    maintenanceRepository.save(maint1);
    maintenanceRepository.save(maint2);

    // 6. Seed Audits
    AuditCycleEntity audit = new AuditCycleEntity(null, "Q3 IT Services Audit", "IT Services", LocalDate.now().minusDays(10), LocalDate.now().plusDays(20), AuditStatus.ACTIVE, List.of(arun.getId()), new ArrayList<>());
    audit = auditCycleRepository.save(audit);

    AuditResultEntity result1 = new AuditResultEntity(null, audit.getId(), dell.getId(), dell.getAssetTag(), arun.getId(), AuditResultStatus.VERIFIED, "Verified physically", false);
    AuditResultEntity result2 = new AuditResultEntity(null, audit.getId(), forklift.getId(), forklift.getAssetTag(), arun.getId(), AuditResultStatus.DAMAGED, "Forklift has a hydraulic leak", false);
    
    audit.getResults().addAll(List.of(result1, result2));
    auditCycleRepository.save(audit);

    // 7. Seed Activity Logs & Notifications
    activityLogRepository.save(new ActivityLogEntity(null, admin.getId(), "MAINTENANCE_APPROVED", "MaintenanceRequest", maint1.getId(), Instant.now().minusSeconds(1680)));
    notificationRepository.save(new NotificationEntity(null, arun.getId(), "MAINTENANCE_APPROVED", "Maintenance approved for AF-0004", "Critical priority maintenance approved for Forklift A", false, Instant.now().minusSeconds(1680)));
  }
}
