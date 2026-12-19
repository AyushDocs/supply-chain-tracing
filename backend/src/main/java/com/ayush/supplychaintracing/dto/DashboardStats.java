package com.ayush.supplychaintracing.dto;

import java.util.List;

public record DashboardStats(
    long totalBatches,
    long totalTransfers,
    long totalAudits,
    long compliantBatches,
    long nonCompliantBatches
) {}
