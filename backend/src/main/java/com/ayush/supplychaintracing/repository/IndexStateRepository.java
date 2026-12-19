package com.ayush.supplychaintracing.repository;

import com.ayush.supplychaintracing.entity.IndexState;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IndexStateRepository extends JpaRepository<IndexState, String> {
}
