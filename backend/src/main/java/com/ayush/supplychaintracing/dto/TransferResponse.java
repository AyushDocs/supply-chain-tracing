package com.ayush.supplychaintracing.dto;

public record TransferResponse(
    String fromAddress,
    String toAddress,
    Long timestamp,
    Long blockNumber,
    String txHash
) {}
