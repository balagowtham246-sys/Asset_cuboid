package com.assetflow.repository;

import com.assetflow.entity.AssetCategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AssetCategoryRepository extends JpaRepository<AssetCategoryEntity, Long> {
    Optional<AssetCategoryEntity> findByNameIgnoreCase(String name);
}
