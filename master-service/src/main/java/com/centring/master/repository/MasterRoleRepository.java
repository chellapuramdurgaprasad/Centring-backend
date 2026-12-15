
package com.centring.master.repository;

import com.centring.master.entity.MasterRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface MasterRoleRepository
        extends JpaRepository<MasterRole, Long> {

    Optional<MasterRole> findByRoleCode(String roleCode);
}
