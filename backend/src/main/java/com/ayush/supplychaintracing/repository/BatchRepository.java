package com.ayush.supplychaintracing.repository;

import com.ayush.supplychaintracing.entity.BatchEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BatchRepository extends JpaRepository<BatchEntity, Long> {
    Optional<BatchEntity> findByBatchId(String batchId);
    List<BatchEntity> findByManufacturer(String manufacturer);
    List<BatchEntity> findByCurrentOwner(String owner);
    List<BatchEntity> findByDrugNameContainingIgnoreCase(String drugName);
    List<BatchEntity> findByStatus(Integer status);
    List<BatchEntity> findByManufacturerIgnoreCase(String manufacturer);
    List<BatchEntity> findByStatusAndManufacturerIgnoreCase(Integer status, String manufacturer);
    boolean existsByBatchId(String batchId);
}
