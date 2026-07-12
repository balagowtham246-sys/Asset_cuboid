package com.assetflow.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "asset_categories")
public class AssetCategoryEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "optional_fields", columnDefinition = "TEXT")
    private String optionalFields; // Stored as comma separated or JSON

    public AssetCategoryEntity() {}

    public AssetCategoryEntity(Long id, String name, String optionalFields) {
        this.id = id;
        this.name = name;
        this.optionalFields = optionalFields;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getOptionalFields() { return optionalFields; }
    public void setOptionalFields(String optionalFields) { this.optionalFields = optionalFields; }
}
