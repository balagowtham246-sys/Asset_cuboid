package com.assetflow.entity;

import com.assetflow.model.AssetFlowModels.*;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "audit_cycles")
public class AuditCycleEntity {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String name;

  @Column(name = "scope_location")
  private String scope;

  @Column(name = "starts_on", nullable = false)
  private LocalDate startsOn;

  @Column(name = "ends_on", nullable = false)
  private LocalDate endsOn;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private AuditStatus status;

  @Convert(converter = LongListConverter.class)
  @Column(name = "auditor_ids")
  private List<Long> auditorIds = new ArrayList<>();

  @OneToMany(mappedBy = "auditCycleId", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
  private List<AuditResultEntity> results = new ArrayList<>();

  public AuditCycleEntity() {}

  public AuditCycleEntity(Long id, String name, String scope, LocalDate startsOn, LocalDate endsOn, AuditStatus status, List<Long> auditorIds, List<AuditResultEntity> results) {
    this.id = id;
    this.name = name;
    this.scope = scope;
    this.startsOn = startsOn;
    this.endsOn = endsOn;
    this.status = status;
    this.auditorIds = auditorIds;
    this.results = results;
  }

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }
  public String getName() { return name; }
  public void setName(String name) { this.name = name; }
  public String getScope() { return scope; }
  public void setScope(String scope) { this.scope = scope; }
  public LocalDate getStartsOn() { return startsOn; }
  public void setStartsOn(LocalDate startsOn) { this.startsOn = startsOn; }
  public LocalDate getEndsOn() { return endsOn; }
  public void setEndsOn(LocalDate endsOn) { this.endsOn = endsOn; }
  public AuditStatus getStatus() { return status; }
  public void setStatus(AuditStatus status) { this.status = status; }
  public List<Long> getAuditorIds() { return auditorIds; }
  public void setAuditorIds(List<Long> auditorIds) { this.auditorIds = auditorIds; }
  public List<AuditResultEntity> getResults() { return results; }
  public void setResults(List<AuditResultEntity> results) { this.results = results; }
}
