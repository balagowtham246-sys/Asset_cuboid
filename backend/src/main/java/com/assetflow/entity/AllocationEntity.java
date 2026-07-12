package com.assetflow.entity;

import com.assetflow.model.AssetFlowModels.*;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "asset_allocations")
public class AllocationEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(name = "asset_id", nullable = false)
  private long assetId;

  @Column(name = "asset_tag", nullable = false)
  private String assetTag;

  @Column(nullable = false)
  private String holder;

  @Column(name = "expected_return_date")
  private LocalDate expectedReturnDate;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private AllocationStatus status;

  @Column(name = "check_in_notes")
  private String checkInNotes;

  public AllocationEntity() {}

  public AllocationEntity(Long id, long assetId, String assetTag, String holder, LocalDate expectedReturnDate, AllocationStatus status, String checkInNotes) {
    this.id = id;
    this.assetId = assetId;
    this.assetTag = assetTag;
    this.holder = holder;
    this.expectedReturnDate = expectedReturnDate;
    this.status = status;
    this.checkInNotes = checkInNotes;
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public long getAssetId() { return assetId; }
  public void setAssetId(long assetId) { this.assetId = assetId; }
  public String getAssetTag() { return assetTag; }
  public void setAssetTag(String assetTag) { this.assetTag = assetTag; }
  public String getHolder() { return holder; }
  public void setHolder(String holder) { this.holder = holder; }
  public LocalDate getExpectedReturnDate() { return expectedReturnDate; }
  public void setExpectedReturnDate(LocalDate expectedReturnDate) { this.expectedReturnDate = expectedReturnDate; }
  public AllocationStatus getStatus() { return status; }
  public void setStatus(AllocationStatus status) { this.status = status; }
  public String getCheckInNotes() { return checkInNotes; }
  public void setCheckInNotes(String checkInNotes) { this.checkInNotes = checkInNotes; }
}
