package com.assetflow.repository;

import com.assetflow.entity.AuditCycleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditCycleRepository extends JpaRepository<AuditCycleEntity, Long> {
}
