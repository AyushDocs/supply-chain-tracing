package com.ayush.supplychaintracing.controller;

import com.ayush.supplychaintracing.dto.*;
import com.ayush.supplychaintracing.service.BatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/batches")
@RequiredArgsConstructor
@CrossOrigin(origins = "${app.cors-origins}")
public class BatchController {

    private final BatchService batchService;

    @GetMapping
    public ResponseEntity<List<BatchResponse>> getAllBatches() {
        return ResponseEntity.ok(batchService.getAllBatches());
    }

    @GetMapping("/{batchId}")
    public ResponseEntity<BatchResponse> getBatch(@PathVariable String batchId) {
        return batchService.getBatch(batchId)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<BatchResponse>> searchBatches(@RequestParam String q) {
        return ResponseEntity.ok(batchService.searchBatches(q));
    }

    @GetMapping("/manufacturer/{manufacturer}")
    public ResponseEntity<List<BatchResponse>> getBatchesByManufacturer(@PathVariable String manufacturer) {
        return ResponseEntity.ok(batchService.getBatchesByManufacturer(manufacturer));
    }

    @GetMapping("/owner/{owner}")
    public ResponseEntity<List<BatchResponse>> getBatchesByOwner(@PathVariable String owner) {
        return ResponseEntity.ok(batchService.getBatchesByOwner(owner));
    }

    @GetMapping("/stats")
    public ResponseEntity<DashboardStats> getStats() {
        return ResponseEntity.ok(batchService.getStats());
    }

    @GetMapping("/filter")
    public ResponseEntity<List<BatchResponse>> getFiltered(
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String manufacturer) {
        return ResponseEntity.ok(batchService.getBatchesFiltered(status, manufacturer));
    }
}
