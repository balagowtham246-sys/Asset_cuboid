package com.assetflow.controller;

import com.assetflow.model.AssetFlowModels.*;
import com.assetflow.service.AuditService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/audit-cycles")
public class AuditController {
  private final AuditService auditService;

  public AuditController(AuditService auditService) {
    this.auditService = auditService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public AuditCycle create(@Valid @RequestBody CreateAuditCycle request) {
    return auditService.create(request);
  }

  @GetMapping
  public List<AuditCycle> list() {
    return auditService.list();
  }

  @PostMapping("/{id}/auditors/{employeeId}")
  public AuditCycle assignAuditor(@PathVariable("id") long id, @PathVariable("employeeId") long employeeId) {
    return auditService.assignAuditor(id, employeeId);
  }

  @PostMapping("/{id}/results")
  public AuditCycle recordResult(@PathVariable("id") long id, @Valid @RequestBody AuditResult result) {
    return auditService.recordResult(id, result);
  }

  @PostMapping("/{id}/close")
  public AuditCycle close(@PathVariable("id") long id) {
    return auditService.close(id);
  }

  @GetMapping("/{id}/discrepancies")
  public List<AuditResult> discrepancies(@PathVariable("id") long id) {
    return auditService.discrepancies(id);
  }
}
