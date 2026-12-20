
package com.centring.master.service.impl;

import com.centring.master.dto.request.MasterRegistrationRequest;
import com.centring.master.dto.response.MasterRegistrationResponse;
import com.centring.master.entity.MasterOrganization;
import com.centring.master.entity.MasterRole;
import com.centring.master.entity.MasterUser;
import com.centring.master.entity.MasterUserRole;
import com.centring.master.repository.MasterOrganizationRepository;
import com.centring.master.repository.MasterRoleRepository;
import com.centring.master.repository.MasterUserRepository;
import com.centring.master.repository.MasterUserRoleRepository;
import com.centring.master.service.MasterRegistrationService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class MasterRegistrationServiceImpl implements MasterRegistrationService {

    private final MasterOrganizationRepository organizationRepository;
    private final MasterUserRepository userRepository;
    private final MasterRoleRepository roleRepository;
    private final MasterUserRoleRepository userRoleRepository;
    private final OrganizationCodeGenerator codeGenerator;
    private final PasswordEncoder passwordEncoder;

    public MasterRegistrationServiceImpl(
            MasterOrganizationRepository organizationRepository,
            MasterUserRepository userRepository,
            MasterRoleRepository roleRepository,
            MasterUserRoleRepository userRoleRepository,
            OrganizationCodeGenerator codeGenerator,
            PasswordEncoder passwordEncoder) {

        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.codeGenerator = codeGenerator;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public MasterRegistrationResponse registerMaster(
            MasterRegistrationRequest request) {

        // 1. Check duplicate mobile number
        if (userRepository.existsByMobileNumber(request.getMobileNumber())) {
            throw new IllegalArgumentException(
                    "This mobile number is already registered."
            );
        }

        // 2. Generate organization code
//        String organizationCode =
//                codeGenerator.generateOrganizationCode(request.getStateCode());

        // 3. Create organization
        MasterOrganization organization = new MasterOrganization();

        organization.setOrganizationCode(request.getStateCode());
        organization.setOrganizationName(request.getOrganizationName());
        organization.setUnionName(request.getUnionName());
        organization.setOwnerName(
                request.getFirstName() + " " +
                        (request.getLastName() == null ? "" : request.getLastName())
        );
        organization.setMobileNumber(request.getMobileNumber());
        organization.setEmail(request.getEmail());
        organization.setStateCode(request.getStateCode());
        organization.setDistrictCode(request.getDistrictCode());
        organization.setAddress(request.getAddress());
        organization.setOrganizationStatus("ACTIVE");

        MasterOrganization savedOrganization =
                organizationRepository.save(organization);

        // 4. Create owner account
        MasterUser user = new MasterUser();

        user.setOrganizationId(savedOrganization.getOrganizationId());
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setMobileNumber(request.getMobileNumber());
        user.setEmail(request.getEmail());

        // 5. Encrypt password
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        user.setUserStatus("ACTIVE");

        MasterUser savedUser = userRepository.save(user);

        // 6. Find OWNER role
        MasterRole ownerRole = roleRepository.findByRoleCode("OWNER")
                .orElseThrow(() -> new IllegalStateException(
                        "OWNER role is not configured in the database."
                ));

        // 7. Assign OWNER role
        MasterUserRole userRole = new MasterUserRole();

        userRole.setUserId(savedUser.getUserId());
        userRole.setRoleId(ownerRole.getRoleId());

        userRoleRepository.save(userRole);

        // 8. Prepare response
        MasterRegistrationResponse response =
                new MasterRegistrationResponse();

        response.setOrganizationId(savedOrganization.getOrganizationId());
        response.setOrganizationCode(request.getStateCode());
        response.setOrganizationName(savedOrganization.getOrganizationName());
        response.setUserId(savedUser.getUserId());
        response.setOwnerName(savedOrganization.getOwnerName());
        response.setMobileNumber(savedUser.getMobileNumber());
        response.setMessage("Master registered successfully.");

        return response;
    }
}

// Hyderabad => id
// registration => id
// Telanagna => 35 => Nizamabad => NZB

//