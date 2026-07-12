package com.assetflow.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "departments")
public class DepartmentEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "head_employee_id")
    private Long headEmployeeId;

    @Column(name = "parent_department_id")
    private Long parentDepartmentId;

    @Column(nullable = false)
    private String status; // "ACTIVE" or "INACTIVE"

    public DepartmentEntity() {}

    public DepartmentEntity(Long id, String name, Long headEmployeeId, Long parentDepartmentId, String status) {
        this.id = id;
        this.name = name;
        this.headEmployeeId = headEmployeeId;
        this.parentDepartmentId = parentDepartmentId;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public Long getHeadEmployeeId() { return headEmployeeId; }
    public void setHeadEmployeeId(Long headEmployeeId) { this.headEmployeeId = headEmployeeId; }
    
    public Long getParentDepartmentId() { return parentDepartmentId; }
    public void setParentDepartmentId(Long parentDepartmentId) { this.parentDepartmentId = parentDepartmentId; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
