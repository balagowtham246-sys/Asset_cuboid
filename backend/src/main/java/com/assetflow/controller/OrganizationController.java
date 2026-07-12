package com.assetflow.controller;

import com.assetflow.model.AssetFlowModels.*;
import com.assetflow.service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/organization")
public class OrganizationController {
    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    // Departments
    @GetMapping("/departments")
    public List<Department> getDepartments() {
        return organizationService.listDepartments();
    }

    @PostMapping("/departments")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public Department createDepartment(@Valid @RequestBody DepartmentRequest request) {
        return organizationService.createDepartment(request);
    }

    @PutMapping("/departments/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Department updateDepartment(@PathVariable("id") long id, @Valid @RequestBody DepartmentRequest request) {
        return organizationService.updateDepartment(id, request);
    }

    // Asset Categories
    @GetMapping("/categories")
    public List<AssetCategory> getCategories() {
        return organizationService.listCategories();
    }

    @PostMapping("/categories")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public AssetCategory createCategory(@Valid @RequestBody AssetCategoryRequest request) {
        return organizationService.createCategory(request);
    }

    @PutMapping("/categories/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public AssetCategory updateCategory(@PathVariable("id") long id, @Valid @RequestBody AssetCategoryRequest request) {
        return organizationService.updateCategory(id, request);
    }

    // Employees
    @PatchMapping("/employees/{id}/department")
    @PreAuthorize("hasRole('ADMIN')")
    public Employee assignDepartment(@PathVariable("id") long id, @RequestBody Map<String, Long> payload) {
        Long departmentId = payload.get("departmentId");
        return organizationService.assignDepartment(id, departmentId);
    }
}
