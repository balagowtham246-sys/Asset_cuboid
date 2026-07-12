package com.assetflow.controller;

import com.assetflow.model.AssetFlowModels.*;
import com.assetflow.service.MaintenanceService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/maintenance-requests")
public class MaintenanceController {
  private final MaintenanceService maintenanceService;

  public MaintenanceController(MaintenanceService maintenanceService) {
    this.maintenanceService = maintenanceService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public MaintenanceRequest requestMaintenance(@Valid @RequestBody CreateMaintenanceRequest request) {
    return maintenanceService.create(request);
  }

  @GetMapping
  public List<MaintenanceRequest> list() {
    return maintenanceService.list();
  }

  @PatchMapping("/{id}/approve")
  public MaintenanceRequest approve(@PathVariable("id") long id, @RequestBody DecisionRequest request) {
    return maintenanceService.approve(id, request);
  }

  @PatchMapping("/{id}/reject")
  public MaintenanceRequest reject(@PathVariable("id") long id, @RequestBody DecisionRequest request) {
    return maintenanceService.reject(id, request);
  }

  @PatchMapping("/{id}/assign-technician")
  public MaintenanceRequest assignTechnician(@PathVariable("id") long id, @Valid @RequestBody AssignTechnicianRequest request) {
    return maintenanceService.assignTechnician(id, request);
  }

  @PatchMapping("/{id}/start")
  public MaintenanceRequest start(@PathVariable("id") long id) {
    return maintenanceService.start(id);
  }

  @PatchMapping("/{id}/resolve")
  public MaintenanceRequest resolve(@PathVariable("id") long id) {
    return maintenanceService.resolve(id);
  }
}
