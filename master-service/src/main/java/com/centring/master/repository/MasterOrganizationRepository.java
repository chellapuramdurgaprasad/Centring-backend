package com.centring.master.repository;

import com.centring.master.entity.MasterOrganization;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MasterOrganizationRepository
        extends JpaRepository<MasterOrganization, UUID> {

    Optional<MasterOrganization> findByOrganizationCode(String organizationCode);

    boolean existsByOrganizationCode(String organizationCode);
}