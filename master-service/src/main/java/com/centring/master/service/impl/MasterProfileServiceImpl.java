
package com.centring.master.service.impl;

import com.centring.master.dto.request.MasterProfileUpdateRequest;
import com.centring.master.dto.response.MasterProfileResponse;
import com.centring.master.entity.MasterOrganization;
import com.centring.master.entity.MasterRole;
import com.centring.master.entity.MasterUser;
import com.centring.master.entity.MasterUserRole;
import com.centring.master.repository.MasterOrganizationRepository;
import com.centring.master.repository.MasterRoleRepository;
import com.centring.master.repository.MasterUserRepository;
import com.centring.master.repository.MasterUserRoleRepository;
import com.centring.master.service.MasterProfileService;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class MasterProfileServiceImpl implements MasterProfileService {

    private final MasterUserRepository masterUserRepository;
    private final MasterOrganizationRepository masterOrganizationRepository;
    private final MasterUserRoleRepository masterUserRoleRepository;
    private final MasterRoleRepository masterRoleRepository;

    public MasterProfileServiceImpl(
            MasterUserRepository masterUserRepository,
            MasterOrganizationRepository masterOrganizationRepository,
            MasterUserRoleRepository masterUserRoleRepository,
            MasterRoleRepository masterRoleRepository) {

        this.masterUserRepository = masterUserRepository;
        this.masterOrganizationRepository = masterOrganizationRepository;
        this.masterUserRoleRepository = masterUserRoleRepository;
        this.masterRoleRepository = masterRoleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public MasterProfileResponse getMasterProfile(UUID userId) {

        MasterUser masterUser = masterUserRepository.findById(userId)
                .orElseThrow(() ->
                        new BadCredentialsException("Master user not found"));

        MasterOrganization organization =
                masterOrganizationRepository
                        .findById(masterUser.getOrganizationId())
                        .orElseThrow(() ->
                                new IllegalStateException("Organization not found"));

        List<MasterUserRole> userRoles =
                masterUserRoleRepository.findByUserId(userId);

        if (userRoles.isEmpty()) {
            throw new IllegalStateException("No role assigned to master");
        }

        MasterUserRole userRole = userRoles.get(0);

        MasterRole role = masterRoleRepository.findById(userRole.getRoleId())
                .orElseThrow(() ->
                        new IllegalStateException("Assigned role not found"));

        return new MasterProfileResponse(
                masterUser.getUserId(),
                organization.getOrganizationId(),
                masterUser.getFirstName(),
                masterUser.getLastName(),
                masterUser.getMobileNumber(),
                masterUser.getEmail(),
                organization.getOrganizationCode(),
                organization.getOrganizationName(),
                organization.getUnionName(),
                organization.getOwnerName(),
                organization.getStateCode(),
                organization.getDistrictCode(),
                organization.getOrganizationStatus(),
                role.getRoleCode()
        );
    }


    @Override
    @Transactional
    public MasterProfileResponse updateMasterProfile(
            UUID userId,
            MasterProfileUpdateRequest request) {

        MasterUser masterUser = masterUserRepository.findById(userId)
                .orElseThrow(() ->
                        new BadCredentialsException("Master user not found"));

        MasterOrganization organization =
                masterOrganizationRepository
                        .findById(masterUser.getOrganizationId())
                        .orElseThrow(() ->
                                new IllegalStateException("Organization not found"));

        // Update master user details
        if (request.getFirstName() != null) {
            masterUser.setFirstName(request.getFirstName());
        }

        if (request.getLastName() != null) {
            masterUser.setLastName(request.getLastName());
        }

        if (request.getEmail() != null) {
            masterUser.setEmail(request.getEmail());
        }

        // Update organization details
        if (request.getOrganizationName() != null) {
            organization.setOrganizationName(request.getOrganizationName());
        }

        if (request.getUnionName() != null) {
            organization.setUnionName(request.getUnionName());
        }

        if (request.getAddress() != null) {
            organization.setAddress(request.getAddress());
        }

        if (request.getDistrictCode() != null) {
            organization.setDistrictCode(request.getDistrictCode());
        }

        // Prepare updated profile response
        return getMasterProfile(userId);
    }

}
