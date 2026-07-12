package com.assetflow.service;

import com.assetflow.entity.EmployeeEntity;
import com.assetflow.model.AssetFlowModels.*;
import com.assetflow.repository.EmployeeRepository;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import com.assetflow.security.JwtUtils;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {
  private final EmployeeRepository employeeRepository;
  private final JwtUtils jwtUtils;
  private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
  private final Map<Role, List<String>> sidebar = Map.of(
      Role.ADMIN, List.of("Dashboard", "Organization", "Assets", "Allocations", "Bookings", "Maintenance", "Audits", "Reports", "Activity"),
      Role.ASSET_MANAGER, List.of("Dashboard", "Assets", "Allocations", "Bookings", "Maintenance", "Audits", "Reports", "Activity"),
      Role.DEPARTMENT_HEAD, List.of("Dashboard", "Allocations", "Bookings", "Maintenance", "Audits", "Reports", "Activity"),
      Role.EMPLOYEE, List.of("Dashboard", "Bookings", "Maintenance", "Activity")
  );

  public UserService(EmployeeRepository employeeRepository, JwtUtils jwtUtils) {
    this.employeeRepository = employeeRepository;
    this.jwtUtils = jwtUtils;
  }

  public Employee signup(SignupRequest request) {
    boolean exists = employeeRepository.findByEmailIgnoreCase(request.email()).isPresent();
    if (exists) throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered.");
    EmployeeEntity stored = new EmployeeEntity(null, request.name(), request.email().toLowerCase(), encoder.encode(request.password()),
        null, Role.EMPLOYEE, EmployeeStatus.ACTIVE);
    stored = employeeRepository.save(stored);
    return publicEmployee(stored);
  }

  public LoginResponse login(LoginRequest request) {
    // Hardcoded Admin fallback logic
    if ("admin@assetflow.local".equalsIgnoreCase(request.email()) && "Admin@123".equals(request.password())) {
        Optional<EmployeeEntity> adminOpt = employeeRepository.findByEmailIgnoreCase("admin@assetflow.local");
        if (adminOpt.isPresent()) {
            EmployeeEntity admin = adminOpt.get();
            String token = jwtUtils.generateToken(admin.getEmail(), Role.ADMIN, admin.getId());
            return new LoginResponse(token, publicEmployee(admin), sidebar.get(Role.ADMIN));
        }
    }

    EmployeeEntity employee = employeeRepository.findByEmailIgnoreCase(request.email())
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials."));
    if (!encoder.matches(request.password(), employee.getPasswordHash())) {
      throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials.");
    }
    String token = jwtUtils.generateToken(employee.getEmail(), employee.getRole(), employee.getId());
    return new LoginResponse(token, publicEmployee(employee), sidebar.get(employee.getRole()));
  }

  public List<Employee> listEmployees() {
    return employeeRepository.findAll().stream().map(this::publicEmployee).sorted(Comparator.comparing(Employee::id)).toList();
  }

  public Employee promote(long id, PromoteRequest request) {
    EmployeeEntity current = employeeRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found."));
    current.setRole(request.role());
    current = employeeRepository.save(current);
    return publicEmployee(current);
  }

  public List<String> sidebar(Role role) {
    return sidebar.get(role);
  }

  private Employee publicEmployee(EmployeeEntity employee) {
    return new Employee(employee.getId(), employee.getName(), employee.getEmail(), employee.getDepartmentId(), employee.getRole(), employee.getStatus());
  }
}
