package com.ayush.supplychaintracing.repository;

import com.ayush.supplychaintracing.entity.TransferEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransferRepository extends JpaRepository<TransferEntity, Long> {
    List<TransferEntity> findByBatchIdOrderByTimestampAsc(String batchId);
}
