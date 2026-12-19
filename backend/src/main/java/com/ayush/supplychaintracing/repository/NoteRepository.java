package com.ayush.supplychaintracing.repository;

import com.ayush.supplychaintracing.entity.NoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NoteRepository extends JpaRepository<NoteEntity, Long> {
    List<NoteEntity> findByBatchIdOrderByCreatedAtDesc(String batchId);
    List<NoteEntity> findByAuthorAddressOrderByCreatedAtDesc(String authorAddress);
    long countByBatchId(String batchId);
}
