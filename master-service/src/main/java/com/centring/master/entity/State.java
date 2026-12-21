package com.centring.master.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Entity
@Table(name = "states_and_districts")
public class State {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "state_name", nullable = false, unique = true)
    private String stateName;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "districts", columnDefinition = "jsonb", nullable = false)
    private List<String> districts;

    public Long getId() {
        return id;
    }

    public String getStateName() {
        return stateName;
    }

    public List<String> getDistricts() {
        return districts;
    }
}
