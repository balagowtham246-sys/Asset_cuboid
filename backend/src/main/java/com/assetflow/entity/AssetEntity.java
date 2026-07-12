package com.assetflow.entity;

import com.assetflow.model.AssetFlowModels.*;
import jakarta.persistence.*;

@Entity
@Table(name = "assets")
public class AssetEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "asset_tag", nullable = false, unique = true)
  private String assetTag;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private String category;

  @Column(name = "serial_number")
  private String serialNumber;

  private String location;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private AssetStatus status;

  @Column(name = "shared_bookable", nullable = false)
  private boolean sharedBookable;

  @Column(name = "condition_label")
  private String condition;

  @Column(name = "acquisition_date")
  private java.time.LocalDate acquisitionDate;

  @Column(name = "acquisition_cost")
  private Double acquisitionCost;

  @Column(name = "photo_url")
  private String photoUrl;

  public AssetEntity() {}

  public AssetEntity(Long id, String assetTag, String name, String category, String serialNumber, String location, AssetStatus status, boolean sharedBookable, String condition, java.time.LocalDate acquisitionDate, Double acquisitionCost, String photoUrl) {
    this.id = id;
    this.assetTag = assetTag;
    this.name = name;
    this.category = category;
    this.serialNumber = serialNumber;
    this.location = location;
    this.status = status;
    this.sharedBookable = sharedBookable;
    this.condition = condition;
    this.acquisitionDate = acquisitionDate;
    this.acquisitionCost = acquisitionCost;
    this.photoUrl = photoUrl;
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getAssetTag() { return assetTag; }
  public void setAssetTag(String assetTag) { this.assetTag = assetTag; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getCategory() { return category; }
  public void setCategory(String category) { this.category = category; }
  public String getSerialNumber() { return serialNumber; }
  public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
  public String getLocation() { return location; }
  public void setLocation(String location) { this.location = location; }
  public AssetStatus getStatus() { return status; }
  public void setStatus(AssetStatus status) { this.status = status; }
  public boolean isSharedBookable() { return sharedBookable; }
  public void setSharedBookable(boolean sharedBookable) { this.sharedBookable = sharedBookable; }
  public String getCondition() { return condition; }
  public void setCondition(String condition) { this.condition = condition; }
  public java.time.LocalDate getAcquisitionDate() { return acquisitionDate; }
  public void setAcquisitionDate(java.time.LocalDate acquisitionDate) { this.acquisitionDate = acquisitionDate; }
  public Double getAcquisitionCost() { return acquisitionCost; }
  public void setAcquisitionCost(Double acquisitionCost) { this.acquisitionCost = acquisitionCost; }
  public String getPhotoUrl() { return photoUrl; }
  public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
}
