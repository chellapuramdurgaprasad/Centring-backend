
package com.centring.master.repository;

import com.centring.master.entity.MasterUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface MasterUserRepository
        extends JpaRepository<MasterUser, UUID> {

    Optional<MasterUser> findByMobileNumber(String mobileNumber);

    boolean existsByMobileNumber(String mobileNumber);

    Optional<MasterUser> findByUserId(UUID userId);
}
