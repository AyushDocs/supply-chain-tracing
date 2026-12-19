package com.ayush.supplychaintracing.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "index_state")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class IndexState {

    @Id
    @Column(nullable = false)
    private String key;

    private Long value;
}
