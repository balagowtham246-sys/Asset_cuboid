package com.assetflow.service;

import com.assetflow.entity.AuditCycleEntity;
import com.assetflow.entity.AuditResultEntity;
import com.assetflow.model.AssetFlowModels.*;
import com.assetflow.repository.AuditCycleRepository;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuditService {
  private final AuditCycleRepository auditCycleRepository;

  public AuditService(AuditCycleRepository auditCycleRepository) {
    this.auditCycleRepository = auditCycleRepository;
  }

  public AuditCycle create(CreateAuditCycle request) {
    if (request.startsOn().isAfter(request.endsOn())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Audit start date must be before end date.");
    }
    AuditCycleEntity cycle = new AuditCycleEntity(null, request.name(), request.scope(), request.startsOn(),
        request.endsOn(), AuditStatus.DRAFT, new ArrayList<>(), new ArrayList<>());
    cycle = auditCycleRepository.save(cycle);
    return publicCycle(cycle);
  }

  public List<AuditCycle> list() {
    return auditCycleRepository.findAll().stream()
        .map(this::publicCycle)
        .sorted(Comparator.comparing(AuditCycle::id))
        .toList();
  }

  public AuditCycle assignAuditor(long id, long employeeId) {
    AuditCycleEntity cycle = requireOpenEntity(id);
    List<Long> auditors = new ArrayList<>(cycle.getAuditorIds());
    if (!auditors.contains(employeeId)) auditors.add(employeeId);
    cycle.setAuditorIds(auditors);
    cycle = auditCycleRepository.save(cycle);
    return publicCycle(cycle);
  }

  public AuditCycle recordResult(long id, AuditResult result) {
    AuditCycleEntity cycle = requireOpenEntity(id);
    if (!cycle.getAuditorIds().contains(result.auditorId())) {
      throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Employee is not assigned as auditor for this cycle.");
    }
    
    Optional<AuditResultEntity> existing = cycle.getResults().stream()
        .filter(r -> r.getAssetId() == result.assetId())
        .findFirst();

    if (existing.isPresent()) {
      AuditResultEntity current = existing.get();
      current.setResult(result.result());
      current.setNotes(result.notes());
      current.setLocked(false);
      current.setAuditorId(result.auditorId());
    } else {
      AuditResultEntity resultEntity = new AuditResultEntity(null, cycle.getId(), result.assetId(), result.assetTag(), result.auditorId(), result.result(), result.notes(), false);
      cycle.getResults().add(resultEntity);
    }
    
    cycle = auditCycleRepository.save(cycle);
    return publicCycle(cycle);
  }

  public AuditCycle close(long id) {
    AuditCycleEntity cycle = requireOpenEntity(id);
    cycle.setStatus(AuditStatus.CLOSED);
    for (AuditResultEntity result : cycle.getResults()) {
      result.setLocked(true);
    }
    cycle = auditCycleRepository.save(cycle);
    return publicCycle(cycle);
  }

  public List<AuditResult> discrepancies(long id) {
    AuditCycleEntity cycle = auditCycleRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Audit cycle not found."));
    return cycle.getResults().stream()
        .filter(result -> result.getResult() == AuditResultStatus.MISSING || result.getResult() == AuditResultStatus.DAMAGED)
        .map(this::publicResult)
        .toList();
  }

  private AuditCycleEntity requireOpenEntity(long id) {
    AuditCycleEntity cycle = auditCycleRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Audit cycle not found."));
    if (cycle.getStatus() == AuditStatus.CLOSED) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Closed audit cycles are locked.");
    }
    return cycle;
  }

  private AuditCycle publicCycle(AuditCycleEntity entity) {
    List<AuditResult> results = entity.getResults().stream()
        .map(this::publicResult)
        .toList();
    return new AuditCycle(entity.getId(), entity.getName(), entity.getScope(), entity.getStartsOn(), entity.getEndsOn(),
        entity.getStatus(), entity.getAuditorIds(), results);
  }

  private AuditResult publicResult(AuditResultEntity entity) {
    return new AuditResult(entity.getAssetId(), entity.getAssetTag(), entity.getAuditorId(), entity.getResult(), entity.getNotes(), entity.isLocked());
  }
}
