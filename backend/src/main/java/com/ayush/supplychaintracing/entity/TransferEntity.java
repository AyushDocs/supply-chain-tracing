package com.ayush.supplychaintracing.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "transfers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransferEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String batchId;

    private String fromAddress;
    private String toAddress;
    private Long timestamp;

    private Long blockNumber;
    private String txHash;
}
