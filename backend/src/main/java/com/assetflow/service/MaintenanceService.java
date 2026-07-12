package com.assetflow.service;

import com.assetflow.entity.MaintenanceEntity;
import com.assetflow.model.AssetFlowModels.*;
import com.assetflow.repository.AssetRepository;
import com.assetflow.repository.MaintenanceRepository;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MaintenanceService {
  private final MaintenanceRepository maintenanceRepository;
  private final AssetRepository assetRepository;

  public MaintenanceService(MaintenanceRepository maintenanceRepository, AssetRepository assetRepository) {
    this.maintenanceRepository = maintenanceRepository;
    this.assetRepository = assetRepository;
  }

  public MaintenanceRequest create(CreateMaintenanceRequest request) {
    MaintenanceEntity entity = new MaintenanceEntity(null, request.assetTag(), request.issue(),
        request.priority(), MaintenanceStatus.PENDING, null, null, Instant.now());
    entity = maintenanceRepository.save(entity);
    return publicRequest(entity);
  }

  public List<MaintenanceRequest> list() {
    return maintenanceRepository.findAll().stream()
        .map(this::publicRequest)
        .sorted(Comparator.comparing(MaintenanceRequest::createdAt).reversed())
        .toList();
  }

  public MaintenanceRequest approve(long id, DecisionRequest request) {
    MaintenanceEntity current = requireStatus(id, MaintenanceStatus.PENDING);
    current.setStatus(MaintenanceStatus.APPROVED);
    current.setApproverId(request.approverId());
    current = maintenanceRepository.save(current);

    assetRepository.findByAssetTag(current.getAssetTag()).ifPresent(asset -> {
      asset.setStatus(com.assetflow.model.AssetFlowModels.AssetStatus.UNDER_MAINTENANCE);
      assetRepository.save(asset);
    });

    return publicRequest(current);
  }

  public MaintenanceRequest reject(long id, DecisionRequest request) {
    MaintenanceEntity current = requireStatus(id, MaintenanceStatus.PENDING);
    current.setStatus(MaintenanceStatus.REJECTED);
    current.setApproverId(request.approverId());
    current = maintenanceRepository.save(current);
    return publicRequest(current);
  }

  public MaintenanceRequest assignTechnician(long id, AssignTechnicianRequest request) {
    MaintenanceEntity current = requireStatus(id, MaintenanceStatus.APPROVED);
    current.setStatus(MaintenanceStatus.TECHNICIAN_ASSIGNED);
    current.setTechnicianId(request.technicianId());
    current = maintenanceRepository.save(current);
    return publicRequest(current);
  }

  public MaintenanceRequest start(long id) {
    MaintenanceEntity current = requireStatus(id, MaintenanceStatus.TECHNICIAN_ASSIGNED);
    current.setStatus(MaintenanceStatus.IN_PROGRESS);
    current = maintenanceRepository.save(current);
    return publicRequest(current);
  }

  public MaintenanceRequest resolve(long id) {
    MaintenanceEntity current = requireStatus(id, MaintenanceStatus.IN_PROGRESS);
    current.setStatus(MaintenanceStatus.RESOLVED);
    current = maintenanceRepository.save(current);

    assetRepository.findByAssetTag(current.getAssetTag()).ifPresent(asset -> {
      asset.setStatus(com.assetflow.model.AssetFlowModels.AssetStatus.AVAILABLE);
      assetRepository.save(asset);
    });

    return publicRequest(current);
  }

  private MaintenanceEntity requireStatus(long id, MaintenanceStatus status) {
    MaintenanceEntity request = maintenanceRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Maintenance request not found."));
    if (request.getStatus() != status) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Expected status " + status + " but was " + request.getStatus() + ".");
    }
    return request;
  }

  private MaintenanceRequest publicRequest(MaintenanceEntity entity) {
    return new MaintenanceRequest(entity.getId(), entity.getAssetTag(), entity.getIssue(), entity.getPriority(),
        entity.getStatus(), entity.getApproverId(), entity.getTechnicianId(), entity.getCreatedAt());
  }
}
