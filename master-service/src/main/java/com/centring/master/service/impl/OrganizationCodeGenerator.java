
package com.centring.master.service.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Component
public class OrganizationCodeGenerator {

    private final JdbcTemplate jdbcTemplate;

    public OrganizationCodeGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public String generateOrganizationCode(String stateCode) {

//        if (stateCode == null || !stateCode.trim().matches("[A-Za-z]{2}")) {
//            throw new IllegalArgumentException(
//                    "Valid two-letter state code is required"
//            );
//        }

        String normalizedStateCode =
                stateCode.trim().toUpperCase(Locale.ROOT);

        String sql = """
                INSERT INTO organization_code_sequences
                    (state_code, last_sequence)
                VALUES (?, 1)
                ON DUPLICATE KEY UPDATE
                    last_sequence = last_sequence + 1
                """;

        jdbcTemplate.update(sql, normalizedStateCode);

        Long sequence = jdbcTemplate.queryForObject(
                "SELECT last_sequence FROM organization_code_sequences WHERE state_code = ?",
                Long.class,
                normalizedStateCode
        );

        return String.format(
                Locale.ROOT,
                "CEN-%s-%06d",
                normalizedStateCode,
                sequence
        );
    }
}
