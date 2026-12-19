package com.ayush.supplychaintracing.dto;

import java.util.List;

public record BatchResponse(
    String batchId,
    String drugName,
    String ipfsCID,
    Long manufactureDate,
    Long expiryDate,
    String manufacturer,
    String currentOwner,
    String metadataHash,
    Integer status,
    Boolean isAudited,
    Boolean isCompliant,
    List<TransferResponse> transfers,
    List<AuditResponse> audits
) {}
