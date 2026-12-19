package com.ayush.supplychaintracing.repository;

import com.ayush.supplychaintracing.entity.AuditEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditRepository extends JpaRepository<AuditEntity, Long> {
    List<AuditEntity> findByBatchIdOrderByTimestampAsc(String batchId);
}
