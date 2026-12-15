
package com.centring.master.service.impl;

import com.centring.master.dto.request.MasterLoginRequest;
import com.centring.master.dto.response.MasterLoginResponse;
import com.centring.master.entity.MasterOrganization;
import com.centring.master.entity.MasterRole;
import com.centring.master.entity.MasterUser;
import com.centring.master.entity.MasterUserRole;
import com.centring.master.repository.MasterOrganizationRepository;
import com.centring.master.repository.MasterRoleRepository;
import com.centring.master.repository.MasterUserRepository;
import com.centring.master.repository.MasterUserRoleRepository;
import com.centring.master.security.JwtService;
import com.centring.master.service.MasterAuthenticationService;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MasterAuthenticationServiceImpl
        implements MasterAuthenticationService {

    private final MasterUserRepository masterUserRepository;
    private final MasterUserRoleRepository masterUserRoleRepository;
    private final MasterRoleRepository masterRoleRepository;
    private final MasterOrganizationRepository masterOrganizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public MasterAuthenticationServiceImpl(
            MasterUserRepository masterUserRepository,
            MasterUserRoleRepository masterUserRoleRepository,
            MasterRoleRepository masterRoleRepository,
            MasterOrganizationRepository masterOrganizationRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.masterUserRepository = masterUserRepository;
        this.masterUserRoleRepository = masterUserRoleRepository;
        this.masterRoleRepository = masterRoleRepository;
        this.masterOrganizationRepository = masterOrganizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional(readOnly = true)
    public MasterLoginResponse login(MasterLoginRequest request) {

        // 1. Find master using mobile number
        MasterUser masterUser = masterUserRepository
                .findByMobileNumber(request.getMobileNumber())
                .orElseThrow(() ->
                        new BadCredentialsException(
                                "Invalid mobile number or password"));

        // 2. Verify password using BCrypt
        boolean passwordMatches = passwordEncoder.matches(
                request.getPassword(),
                masterUser.getPasswordHash()
        );

        if (!passwordMatches) {
            throw new BadCredentialsException(
                    "Invalid mobile number or password");
        }

        // 3. Check master account status
        if (!"ACTIVE".equalsIgnoreCase(masterUser.getUserStatus())) {
            throw new DisabledException("Master account is inactive");
        }

        // 4. Retrieve assigned role
        List<MasterUserRole> userRoles =
                masterUserRoleRepository.findByUserId(
                        masterUser.getUserId());

        if (userRoles.isEmpty()) {
            throw new DisabledException(
                    "No role assigned to this account");
        }

        // Current implementation uses the first assigned role.
        MasterUserRole userRole = userRoles.get(0);

        MasterRole masterRole = masterRoleRepository
                .findById(userRole.getRoleId())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Assigned role does not exist"));

        // 5. Retrieve organization
        MasterOrganization organization =
                masterOrganizationRepository
                        .findById(masterUser.getOrganizationId())
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Organization does not exist"));

        if (!"ACTIVE".equalsIgnoreCase(
                organization.getOrganizationStatus())) {
            throw new DisabledException(
                    "Organization account is inactive");
        }

        // 6. Generate JWT access token
        String accessToken = jwtService.generateAccessToken(
                masterUser.getUserId(),
                masterUser.getOrganizationId(),
                masterRole.getRoleCode()
        );

        // 7. Return login response
        return new MasterLoginResponse(
                accessToken,
                jwtService.getExpirationMs() / 1000,
                masterUser.getUserId(),
                masterUser.getOrganizationId(),
                organization.getOrganizationCode(),
                organization.getOwnerName(),
                masterRole.getRoleCode()
        );
    }
}
