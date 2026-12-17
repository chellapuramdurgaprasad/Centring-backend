package com.centring.master.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Table(name = "organization_code_sequences")
@Getter
@Setter
public class OrganizationCodeSequence {

    @Id
    @Column(name = "state_code", length = 10, nullable = false)
    private String stateCode;

    @Column(name = "last_sequence", nullable = false)
    private Long lastSequence = 0L;

    @Column(
            name = "updated_at",
            nullable = false,
            insertable = false,
            updatable = false
    )
    private LocalDateTime updatedAt;
}
