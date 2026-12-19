package com.ayush.supplychaintracing.service;

import com.ayush.supplychaintracing.dto.*;
import com.ayush.supplychaintracing.entity.*;
import com.ayush.supplychaintracing.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BatchService {

    private final BatchRepository batchRepository;
    private final TransferRepository transferRepository;
    private final AuditRepository auditRepository;

    public Optional<BatchResponse> getBatch(String batchId) {
        return batchRepository.findByBatchId(batchId).map(this::toResponse);
    }

    public List<BatchResponse> searchBatches(String query) {
        return batchRepository.findByDrugNameContainingIgnoreCase(query).stream()
            .map(this::toResponse)
            .toList();
    }

    public List<BatchResponse> getBatchesByManufacturer(String manufacturer) {
        return batchRepository.findByManufacturer(manufacturer).stream()
            .map(this::toResponse)
            .toList();
    }

    public List<BatchResponse> getBatchesByOwner(String owner) {
        return batchRepository.findByCurrentOwner(owner).stream()
            .map(this::toResponse)
            .toList();
    }

    public List<BatchResponse> getAllBatches() {
        return batchRepository.findAll().stream()
            .map(this::toResponse)
            .toList();
    }

    public List<BatchResponse> getBatchesFiltered(Integer status, String manufacturer) {
        List<BatchEntity> batches;
        if (status != null && manufacturer != null && !manufacturer.isBlank()) {
            batches = batchRepository.findByStatusAndManufacturerIgnoreCase(status, manufacturer);
        } else if (status != null) {
            batches = batchRepository.findByStatus(status);
        } else if (manufacturer != null && !manufacturer.isBlank()) {
            batches = batchRepository.findByManufacturerIgnoreCase(manufacturer);
        } else {
            batches = batchRepository.findAll();
        }
        return batches.stream().map(this::toResponse).toList();
    }

    public DashboardStats getStats() {
        List<BatchEntity> all = batchRepository.findAll();
        long compliant = all.stream().filter(b -> Boolean.TRUE.equals(b.getIsCompliant())).count();
        long nonCompliant = all.stream().filter(b -> Boolean.TRUE.equals(b.getIsAudited()) && !Boolean.TRUE.equals(b.getIsCompliant())).count();

        return new DashboardStats(
            all.size(),
            transferRepository.count(),
            auditRepository.count(),
            compliant,
            nonCompliant
        );
    }

    private BatchResponse toResponse(BatchEntity entity) {
        var transfers = transferRepository.findByBatchIdOrderByTimestampAsc(entity.getBatchId()).stream()
            .map(t -> new TransferResponse(t.getFromAddress(), t.getToAddress(), t.getTimestamp(), t.getBlockNumber(), t.getTxHash()))
            .toList();

        var audits = auditRepository.findByBatchIdOrderByTimestampAsc(entity.getBatchId()).stream()
            .map(a -> new AuditResponse(a.getAuditor(), a.getIsCompliant(), a.getAuditNotesCID(), a.getTimestamp(), a.getBlockNumber(), a.getTxHash()))
            .toList();

        return new BatchResponse(
            entity.getBatchId(),
            entity.getDrugName(),
            entity.getIpfsCID(),
            entity.getManufactureDate(),
            entity.getExpiryDate(),
            entity.getManufacturer(),
            entity.getCurrentOwner(),
            entity.getMetadataHash(),
            entity.getStatus(),
            entity.getIsAudited(),
            entity.getIsCompliant(),
            transfers,
            audits
        );
    }
}
