
package com.centring.master.dto.response;

import java.util.UUID;

public class MasterProfileResponse {

    private UUID userId;
    private UUID organizationId;
    private String firstName;
    private String lastName;
    private String mobileNumber;
    private String email;
    private String organizationCode;
    private String organizationName;
    private String unionName;
    private String ownerName;
    private String stateCode;
    private String districtCode;
    private String organizationStatus;
    private String role;

    public MasterProfileResponse(
            UUID userId,
            UUID organizationId,
            String firstName,
            String lastName,
            String mobileNumber,
            String email,
            String organizationCode,
            String organizationName,
            String unionName,
            String ownerName,
            String stateCode,
            String districtCode,
            String organizationStatus,
            String role) {

        this.userId = userId;
        this.organizationId = organizationId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.mobileNumber = mobileNumber;
        this.email = email;
        this.organizationCode = organizationCode;
        this.organizationName = organizationName;
        this.unionName = unionName;
        this.ownerName = ownerName;
        this.stateCode = stateCode;
        this.districtCode = districtCode;
        this.organizationStatus = organizationStatus;
        this.role = role;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public String getEmail() {
        return email;
    }

    public String getOrganizationCode() {
        return organizationCode;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public String getUnionName() {
        return unionName;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getStateCode() {
        return stateCode;
    }

    public String getDistrictCode() {
        return districtCode;
    }

    public String getOrganizationStatus() {
        return organizationStatus;
    }

    public String getRole() {
        return role;
    }
}
