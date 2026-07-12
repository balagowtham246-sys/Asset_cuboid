package com.assetflow.repository;

import com.assetflow.entity.EmployeeEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends JpaRepository<EmployeeEntity, Long> {
  Optional<EmployeeEntity> findByEmailIgnoreCase(String email);
}
