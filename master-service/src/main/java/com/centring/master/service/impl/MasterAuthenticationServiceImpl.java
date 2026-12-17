
package com.centring.master.service.impl;

import com.centring.master.dto.request.MasterChangePasswordRequest;
import com.centring.master.dto.request.MasterLoginRequest;
import com.centring.master.dto.response.MasterLoginResponse;
import com.centring.master.dto.response.MasterRefreshTokenResponse;
import com.centring.master.entity.MasterOrganization;
import com.centring.master.entity.MasterRole;
import com.centring.master.entity.MasterUser;
import com.centring.master.entity.MasterUserRole;
import com.centring.master.repository.*;
import com.centring.master.security.JwtService;
import com.centring.master.service.MasterAuthenticationService;

import com.centring.master.service.RefreshTokenService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.centring.master.dto.request.MasterRefreshTokenRequest;
import com.centring.master.dto.response.MasterRefreshTokenResponse;
import com.centring.master.entity.MasterRefreshToken;
import org.springframework.security.authentication.BadCredentialsException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import java.util.List;
import java.util.UUID;

@Service
public class MasterAuthenticationServiceImpl
        implements MasterAuthenticationService {

    private final MasterUserRepository masterUserRepository;
    private final MasterUserRoleRepository masterUserRoleRepository;
    private final MasterRoleRepository masterRoleRepository;
    private final MasterOrganizationRepository masterOrganizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final MasterRefreshTokenRepository masterRefreshTokenRepository;

    public MasterAuthenticationServiceImpl(
            MasterUserRepository masterUserRepository,
            MasterUserRoleRepository masterUserRoleRepository,
            MasterRoleRepository masterRoleRepository,
            MasterOrganizationRepository masterOrganizationRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService, RefreshTokenService refreshTokenService,
            MasterRefreshTokenRepository masterRefreshTokenRepository) {

        this.masterUserRepository = masterUserRepository;
        this.masterUserRoleRepository = masterUserRoleRepository;
        this.masterRoleRepository = masterRoleRepository;
        this.masterOrganizationRepository = masterOrganizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
        this.masterRefreshTokenRepository = masterRefreshTokenRepository;
    }

    @Override
    @Transactional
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

        String refreshToken =
                refreshTokenService.createAndSaveRefreshToken(
                        masterUser.getUserId()
                );

        // 7. Return login response
        return new MasterLoginResponse(
                accessToken,
                refreshToken,
                jwtService.getExpirationMs() / 1000,
                masterUser.getUserId(),
                masterUser.getOrganizationId(),
                organization.getOrganizationCode(),
                organization.getOwnerName(),
                masterRole.getRoleCode()

        );
    }


    @Override
    @Transactional
    public void changePassword(
            UUID userId,
            MasterChangePasswordRequest request) {

        // 1. Find the logged-in master
        MasterUser masterUser = masterUserRepository.findById(userId)
                .orElseThrow(() ->
                        new BadCredentialsException("Master user not found"));

        // 2. Verify current password
        boolean passwordMatches = passwordEncoder.matches(
                request.getCurrentPassword(),
                masterUser.getPasswordHash()
        );

        if (!passwordMatches) {
            throw new BadCredentialsException("Current password is incorrect");
        }

        // 3. Check new password and confirmation
        if (!request.getNewPassword()
                .equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException(
                    "New password and confirm password do not match");
        }

        // 4. Prevent reusing the current password
        if (passwordEncoder.matches(
                request.getNewPassword(),
                masterUser.getPasswordHash())) {
            throw new IllegalArgumentException(
                    "New password must be different from current password");
        }

        // 5. Encrypt the new password
        String encodedPassword =
                passwordEncoder.encode(request.getNewPassword());

        // 6. Update database
        masterUser.setPasswordHash(encodedPassword);

        masterUserRepository.save(masterUser);
    }


    @Override
    @Transactional
    public MasterRefreshTokenResponse refreshAccessToken(
            MasterRefreshTokenRequest request) {

        // 1. Calculate hash of the received Refresh Token
        String tokenHash =
                refreshTokenService.hashRefreshToken(request.getRefreshToken());

        // 2. Find the token record in MySQL
        MasterRefreshToken storedToken =
                masterRefreshTokenRepository.findByTokenHash(tokenHash)
                        .orElseThrow(() ->
                                new BadCredentialsException("Invalid refresh token"));

        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        // 3. Check expiry and revocation
        if (storedToken.getRevokedAt() != null
                || !storedToken.getExpiresAt().isAfter(now)) {

            throw new BadCredentialsException(
                    "Refresh token is expired or revoked");
        }

        // 4. Find the master user
        MasterUser masterUser =
                masterUserRepository.findById(storedToken.getUserId())
                        .orElseThrow(() ->
                                new BadCredentialsException("Invalid refresh token"));

        if (!"ACTIVE".equalsIgnoreCase(masterUser.getUserStatus())) {
            throw new BadCredentialsException("Master account is inactive");
        }

        // 5. Find the organization
        MasterOrganization organization =
                masterOrganizationRepository
                        .findById(masterUser.getOrganizationId())
                        .orElseThrow(() ->
                                new BadCredentialsException("Invalid refresh token"));

        if (!"ACTIVE".equalsIgnoreCase(
                organization.getOrganizationStatus())) {
            throw new BadCredentialsException("Organization is inactive");
        }

        // 6. Atomically revoke the old Refresh Token
        int revokedCount = masterRefreshTokenRepository.revokeIfActive(
                tokenHash, now);

        if (revokedCount != 1) {
            throw new BadCredentialsException(
                    "Refresh token is invalid or already used");
        }

        // 7. Find the master role
        var userRoles =
                masterUserRoleRepository.findByUserId(masterUser.getUserId());

        if (userRoles.isEmpty()) {
            throw new BadCredentialsException("Master role not found");
        }

        MasterRole masterRole =
                masterRoleRepository.findById(userRoles.get(0).getRoleId())
                        .orElseThrow(() ->
                                new BadCredentialsException("Master role not found"));

        // 8. Generate a new Access Token
        String newAccessToken = jwtService.generateAccessToken(
                masterUser.getUserId(),
                masterUser.getOrganizationId(),
                masterRole.getRoleCode()
        );

        // 9. Generate and save a new Refresh Token
        String newRefreshToken =
                refreshTokenService.createAndSaveRefreshToken(
                        masterUser.getUserId()
                );

        // 10. Return both new tokens
        return new MasterRefreshTokenResponse(
                newAccessToken,
                newRefreshToken,
                jwtService.getExpirationMs() / 1000
        );
    }


    @Override
    @Transactional
    public void logout(MasterRefreshTokenRequest request) {

        // 1. Hash the received Refresh Token
        String tokenHash =
                refreshTokenService.hashRefreshToken(
                        request.getRefreshToken()
                );

        // 2. Get current UTC time
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        // 3. Revoke the active Refresh Token
        int revokedCount = masterRefreshTokenRepository.revokeIfActive(
                tokenHash,
                now
        );

        // 4. Check whether revocation succeeded
        if (revokedCount != 1) {
            throw new BadCredentialsException(
                    "Invalid, expired or already revoked refresh token"
            );
        }
    }



}
