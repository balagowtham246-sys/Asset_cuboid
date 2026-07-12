package com.assetflow.repository;

import com.assetflow.entity.BookingEntity;
import com.assetflow.model.AssetFlowModels.*;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BookingRepository extends JpaRepository<BookingEntity, Long> {
  List<BookingEntity> findByResourceIgnoreCaseAndStatusNot(String resource, BookingStatus status);
  List<BookingEntity> findByResourceIgnoreCase(String resource);
}
