package com.assetflow.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.assetflow.model.AssetFlowModels.*;
import com.assetflow.service.AssetService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class AssetController {
  private final AssetService assetService;

  public AssetController(AssetService assetService) {
    this.assetService = assetService;
  }

  @PostMapping("/assets")
  @ResponseStatus(HttpStatus.CREATED)
  public Asset register(@Valid @RequestBody RegisterAssetRequest request) {
    return assetService.register(request);
  }

  @GetMapping("/assets")
  public List<Asset> list(@RequestParam(name = "status", required = false) String status) {
    return assetService.list(status);
  }

  @PostMapping("/allocations")
  @ResponseStatus(HttpStatus.CREATED)
  public Allocation allocate(@Valid @RequestBody AllocateAssetRequest request) {
    return assetService.allocate(request);
  }

  @GetMapping("/allocations")
  public List<Allocation> allocations() {
    return assetService.allocations();
  }

  @PatchMapping("/allocations/{id}/return")
  public Allocation returnAsset(@PathVariable("id") long id, @Valid @RequestBody ReturnAssetRequest request) {
    return assetService.returnAsset(id, request);
  }

  @PostMapping("/transfers")
  @ResponseStatus(HttpStatus.CREATED)
  public TransferRequest requestTransfer(@Valid @RequestBody CreateTransferRequest request) {
    return assetService.requestTransfer(request);
  }

  @PostMapping("/transfers/{id}/approve")
  public TransferRequest approveTransfer(@PathVariable("id") long id) {
    return assetService.approveTransfer(id);
  }

  @PostMapping("/transfers/{id}/reject")
  public TransferRequest rejectTransfer(@PathVariable("id") long id) {
    return assetService.rejectTransfer(id);
  }

  @GetMapping("/transfers")
  public List<TransferRequest> transfers() {
    return assetService.transfers();
  }
}
