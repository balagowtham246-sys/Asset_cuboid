package com.assetflow.repository;

import com.assetflow.entity.AssetEntity;
import com.assetflow.model.AssetFlowModels.*;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AssetRepository extends JpaRepository<AssetEntity, Long> {
  Optional<AssetEntity> findByAssetTag(String assetTag);
  List<AssetEntity> findByStatus(AssetStatus status);
}
