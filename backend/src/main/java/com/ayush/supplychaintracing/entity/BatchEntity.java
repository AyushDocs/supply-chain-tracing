package com.ayush.supplychaintracing.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "batches")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class BatchEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String batchId;

    private String drugName;
    private String ipfsCID;
    private Long manufactureDate;
    private Long expiryDate;
    private String manufacturer;
    private String currentOwner;
    private String metadataHash;

    @Column(nullable = false)
    private Integer status;

    private Boolean isAudited;
    private Boolean isCompliant;

    private Long blockNumber;
    private String txHash;

    @Column(nullable = false, updatable = false)
    private Long createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = System.currentTimeMillis() / 1000;
    }
}
