package com.assetflow.entity;

import com.assetflow.model.AssetFlowModels.*;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resource_bookings")
public class BookingEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String resource;

  @Column(nullable = false)
  private String owner;

  @Column(name = "starts_at", nullable = false)
  private LocalDateTime startsAt;

  @Column(name = "ends_at", nullable = false)
  private LocalDateTime endsAt;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private BookingStatus status;

  public BookingEntity() {}

  public BookingEntity(Long id, String resource, String owner, LocalDateTime startsAt, LocalDateTime endsAt, BookingStatus status) {
    this.id = id;
    this.resource = resource;
    this.owner = owner;
    this.startsAt = startsAt;
    this.endsAt = endsAt;
    this.status = status;
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getResource() { return resource; }
  public void setResource(String resource) { this.resource = resource; }
  public String getOwner() { return owner; }
  public void setOwner(String owner) { this.owner = owner; }
  public LocalDateTime getStartsAt() { return startsAt; }
  public void setStartsAt(LocalDateTime startsAt) { this.startsAt = startsAt; }
  public LocalDateTime getEndsAt() { return endsAt; }
  public void setEndsAt(LocalDateTime endsAt) { this.endsAt = endsAt; }
  public BookingStatus getStatus() { return status; }
  public void setStatus(BookingStatus status) { this.status = status; }
}
