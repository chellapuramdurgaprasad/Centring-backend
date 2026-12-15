
package com.centring.master.repository;

import com.centring.master.entity.MasterUserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MasterUserRoleRepository
        extends JpaRepository<MasterUserRole, MasterUserRole.MasterUserRoleId> {

    List<MasterUserRole> findByUserId(UUID userId);

}
