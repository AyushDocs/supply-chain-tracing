package com.ayush.supplychaintracing.dto;

public record AuditResponse(
    String auditor,
    Boolean isCompliant,
    String auditNotesCID,
    Long timestamp,
    Long blockNumber,
    String txHash
) {}
