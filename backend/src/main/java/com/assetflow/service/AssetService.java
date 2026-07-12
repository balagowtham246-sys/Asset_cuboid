package com.assetflow.service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.assetflow.entity.AllocationEntity;
import com.assetflow.entity.AssetEntity;
import com.assetflow.entity.TransferEntity;
import com.assetflow.model.AssetFlowModels.AllocateAssetRequest;
import com.assetflow.model.AssetFlowModels.Allocation;
import com.assetflow.model.AssetFlowModels.AllocationStatus;
import com.assetflow.model.AssetFlowModels.Asset;
import com.assetflow.model.AssetFlowModels.AssetStatus;
import com.assetflow.model.AssetFlowModels.CreateTransferRequest;
import com.assetflow.model.AssetFlowModels.RegisterAssetRequest;
import com.assetflow.model.AssetFlowModels.ReturnAssetRequest;
import com.assetflow.model.AssetFlowModels.TransferRequest;
import com.assetflow.repository.AllocationRepository;
import com.assetflow.repository.AssetRepository;
import com.assetflow.repository.TransferRepository;

@Service
public class AssetService {
  private final AssetRepository assetRepository;
  private final AllocationRepository allocationRepository;
  private final TransferRepository transferRepository;
  private final NotificationService notificationService;

  public AssetService(AssetRepository assetRepository, AllocationRepository allocationRepository, TransferRepository transferRepository, NotificationService notificationService) {
    this.assetRepository = assetRepository;
    this.allocationRepository = allocationRepository;
    this.transferRepository = transferRepository;
    this.notificationService = notificationService;
  }

  public Asset register(RegisterAssetRequest request) {
    long count = assetRepository.count() + 1;
    String tag = "AF-%04d".formatted(count);
    while (assetRepository.findByAssetTag(tag).isPresent()) {
      count++;
      tag = "AF-%04d".formatted(count);
    }
    AssetEntity asset = new AssetEntity(null, tag, request.name(), request.category(), request.serialNumber(),
        request.location(), AssetStatus.AVAILABLE, request.sharedBookable(), "Good",
        request.acquisitionDate(), request.acquisitionCost(), request.photoUrl());
    asset = assetRepository.save(asset);
    notificationService.logActivity(1L, "ASSET_REGISTER", "Asset", asset.getId());
    return publicAsset(asset);
  }

  public List<Asset> list(String status) {
    List<AssetEntity> list;
    if (status == null) {
      list = assetRepository.findAll();
    } else {
      try {
        list = assetRepository.findByStatus(AssetStatus.valueOf(status.toUpperCase()));
      } catch (IllegalArgumentException e) {
        list = List.of();
      }
    }
    return list.stream()
        .map(this::publicAsset)
        .sorted(Comparator.comparing(Asset::assetTag))
        .toList();
  }

  public Allocation allocate(AllocateAssetRequest request) {
    AssetEntity asset = requireAsset(request.assetId());
    Optional<AllocationEntity> active = allocationRepository.findByAssetIdAndStatus(asset.getId(), AllocationStatus.ACTIVE);
    if (active.isPresent()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT,
          "Asset is currently held by " + active.get().getHolder() + ". Create a transfer request instead.");
    }
    if (asset.getStatus() != AssetStatus.AVAILABLE && asset.getStatus() != AssetStatus.RESERVED) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Asset status " + asset.getStatus() + " cannot be allocated.");
    }
    AllocationEntity allocation = new AllocationEntity(null, asset.getId(), asset.getAssetTag(), request.holder(),
        request.expectedReturnDate(), AllocationStatus.ACTIVE, null);
    allocation = allocationRepository.save(allocation);
    asset.setStatus(AssetStatus.ALLOCATED);
    assetRepository.save(asset);
    notificationService.logActivity(1L, "ASSET_ALLOCATE", "Asset", asset.getId());
    return publicAllocation(allocation);
  }

  public Allocation returnAsset(long allocationId, ReturnAssetRequest request) {
    AllocationEntity allocation = allocationRepository.findById(allocationId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Allocation not found."));
    if (allocation.getStatus() != AllocationStatus.ACTIVE) {
      throw new ResponseStatusException(HttpStatus.CONFLICT, "Only active allocations can be returned.");
    }
    allocation.setStatus(AllocationStatus.RETURNED);
    allocation.setCheckInNotes(request.condition() + ": " + request.notes());
    allocation = allocationRepository.save(allocation);

    AssetEntity asset = requireAsset(allocation.getAssetId());
    asset.setStatus(AssetStatus.AVAILABLE);
    assetRepository.save(asset);
    notificationService.logActivity(1L, "ASSET_RETURNED", "Asset", asset.getId());

    return publicAllocation(allocation);
  }

  public TransferRequest requestTransfer(CreateTransferRequest request) {
    if (allocationRepository.findByAssetIdAndStatus(request.assetId(), AllocationStatus.ACTIVE).isEmpty()) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No active allocation exists for this asset.");
    }
    TransferEntity transfer = new TransferEntity(null, request.assetId(), request.requestedBy(),
        request.requestedTo(), "Requested", request.reason());
    transfer = transferRepository.save(transfer);
    return publicTransfer(transfer);
  }

  public TransferRequest approveTransfer(long transferId) {
    TransferEntity transfer = transferRepository.findById(transferId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transfer not found."));
    if (!"Requested".equals(transfer.getStatus())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Transfer is not in Requested state.");
    }
    transfer.setStatus("Approved");
    transfer = transferRepository.save(transfer);

    AllocationEntity currentAlloc = allocationRepository.findByAssetIdAndStatus(transfer.getAssetId(), AllocationStatus.ACTIVE)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Active allocation missing for asset."));
    
    currentAlloc.setStatus(AllocationStatus.TRANSFERRED);
    currentAlloc.setCheckInNotes("Transferred to " + transfer.getRequestedTo());
    allocationRepository.save(currentAlloc);

    AssetEntity asset = requireAsset(transfer.getAssetId());

    AllocationEntity newAlloc = new AllocationEntity(null, asset.getId(), asset.getAssetTag(), transfer.getRequestedTo(),
        currentAlloc.getExpectedReturnDate(), AllocationStatus.ACTIVE, null);
    allocationRepository.save(newAlloc);

    return publicTransfer(transfer);
  }

  public TransferRequest rejectTransfer(long transferId) {
    TransferEntity transfer = transferRepository.findById(transferId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transfer not found."));
    if (!"Requested".equals(transfer.getStatus())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Transfer is not in Requested state.");
    }
    transfer.setStatus("Rejected");
    transfer = transferRepository.save(transfer);
    return publicTransfer(transfer);
  }

  public List<Allocation> allocations() {
    return allocationRepository.findAll().stream()
        .map(this::publicAllocation)
        .sorted(Comparator.comparingLong(Allocation::id))
        .toList();
  }

  public List<TransferRequest> transfers() {
    return transferRepository.findAll().stream()
        .map(this::publicTransfer)
        .sorted(Comparator.comparingLong(TransferRequest::id))
        .toList();
  }

  private AssetEntity requireAsset(long id) {
    return assetRepository.findById(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Asset not found."));
  }

  private Asset publicAsset(AssetEntity entity) {
    return new Asset(entity.getId(), entity.getAssetTag(), entity.getName(), entity.getCategory(), entity.getSerialNumber(),
        entity.getLocation(), entity.getStatus(), entity.isSharedBookable(), entity.getCondition(),
        entity.getAcquisitionDate(), entity.getAcquisitionCost(), entity.getPhotoUrl());
  }

  private Allocation publicAllocation(AllocationEntity entity) {
    return new Allocation(entity.getId(), entity.getAssetId(), entity.getAssetTag(), entity.getHolder(), entity.getExpectedReturnDate(),
        entity.getStatus(), entity.getCheckInNotes());
  }

  private TransferRequest publicTransfer(TransferEntity entity) {
    return new TransferRequest(entity.getId(), entity.getAssetId(), entity.getRequestedBy(), entity.getRequestedTo(),
        entity.getStatus(), entity.getReason());
  }
}
