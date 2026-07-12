package com.assetflow.repository;

import com.assetflow.entity.AllocationEntity;
import com.assetflow.model.AssetFlowModels.*;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AllocationRepository extends JpaRepository<AllocationEntity, Long> {
  Optional<AllocationEntity> findByAssetIdAndStatus(long assetId, AllocationStatus status);
}
