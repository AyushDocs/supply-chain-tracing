package com.ayush.supplychaintracing.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "audits")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuditEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String batchId;

    private String auditor;
    private Boolean isCompliant;
    private String auditNotesCID;
    private Long timestamp;

    private Long blockNumber;
    private String txHash;
}
