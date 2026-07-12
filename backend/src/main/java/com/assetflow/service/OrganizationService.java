package com.assetflow.service;

import com.assetflow.entity.AssetCategoryEntity;
import com.assetflow.entity.DepartmentEntity;
import com.assetflow.entity.EmployeeEntity;
import com.assetflow.model.AssetFlowModels.*;
import com.assetflow.repository.AssetCategoryRepository;
import com.assetflow.repository.DepartmentRepository;
import com.assetflow.repository.EmployeeRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrganizationService {
    private final DepartmentRepository departmentRepository;
    private final AssetCategoryRepository assetCategoryRepository;
    private final EmployeeRepository employeeRepository;

    public OrganizationService(DepartmentRepository departmentRepository,
                               AssetCategoryRepository assetCategoryRepository,
                               EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.assetCategoryRepository = assetCategoryRepository;
        this.employeeRepository = employeeRepository;
    }

    // --- Departments ---
    public List<Department> listDepartments() {
        return departmentRepository.findAll().stream().map(d ->
            new Department(d.getId(), d.getName(), d.getHeadEmployeeId(), d.getParentDepartmentId(), d.getStatus())
        ).toList();
    }

    public Department createDepartment(DepartmentRequest req) {
        if (departmentRepository.findByNameIgnoreCase(req.name()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Department already exists");
        }
        DepartmentEntity entity = new DepartmentEntity(null, req.name(), req.headEmployeeId(), req.parentDepartmentId(), req.status() != null ? req.status() : "ACTIVE");
        entity = departmentRepository.save(entity);
        return new Department(entity.getId(), entity.getName(), entity.getHeadEmployeeId(), entity.getParentDepartmentId(), entity.getStatus());
    }

    public Department updateDepartment(long id, DepartmentRequest req) {
        DepartmentEntity entity = departmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found"));
        entity.setName(req.name());
        entity.setHeadEmployeeId(req.headEmployeeId());
        entity.setParentDepartmentId(req.parentDepartmentId());
        entity.setStatus(req.status() != null ? req.status() : entity.getStatus());
        entity = departmentRepository.save(entity);
        return new Department(entity.getId(), entity.getName(), entity.getHeadEmployeeId(), entity.getParentDepartmentId(), entity.getStatus());
    }

    // --- Asset Categories ---
    public List<AssetCategory> listCategories() {
        return assetCategoryRepository.findAll().stream().map(c ->
            new AssetCategory(c.getId(), c.getName(), c.getOptionalFields())
        ).toList();
    }

    public AssetCategory createCategory(AssetCategoryRequest req) {
        if (assetCategoryRepository.findByNameIgnoreCase(req.name()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        }
        AssetCategoryEntity entity = new AssetCategoryEntity(null, req.name(), req.optionalFields());
        entity = assetCategoryRepository.save(entity);
        return new AssetCategory(entity.getId(), entity.getName(), entity.getOptionalFields());
    }

    public AssetCategory updateCategory(long id, AssetCategoryRequest req) {
        AssetCategoryEntity entity = assetCategoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        entity.setName(req.name());
        entity.setOptionalFields(req.optionalFields());
        entity = assetCategoryRepository.save(entity);
        return new AssetCategory(entity.getId(), entity.getName(), entity.getOptionalFields());
    }

    // --- Employees (Assign Department) ---
    public Employee assignDepartment(long employeeId, Long departmentId) {
        EmployeeEntity emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
        
        if (departmentId != null) {
            departmentRepository.findById(departmentId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Department not found"));
        }
        
        emp.setDepartmentId(departmentId);
        emp = employeeRepository.save(emp);
        return new Employee(emp.getId(), emp.getName(), emp.getEmail(), emp.getDepartmentId(), emp.getRole(), emp.getStatus());
    }
}
