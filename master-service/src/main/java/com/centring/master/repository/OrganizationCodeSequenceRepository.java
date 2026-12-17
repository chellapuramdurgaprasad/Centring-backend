package com.centring.master.repository;

import com.centring.master.entity.OrganizationCodeSequence;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganizationCodeSequenceRepository
        extends JpaRepository<OrganizationCodeSequence, String> {
}
