
package com.centring.master.dto.response;

import java.util.UUID;

public class MasterLoginResponse {

    private String accessToken;
    private String tokenType;
    private long expiresIn;
    private UUID userId;
    private UUID organizationId;
    private String organizationCode;
    private String ownerName;
    private String role;
    private String refreshToken;

    public MasterLoginResponse(
            String accessToken,
            String refreshToken, long expiresIn,
            UUID userId,
            UUID organizationId,
            String organizationCode,
            String ownerName,
            String role) {

        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.tokenType = "Bearer";
        this.expiresIn = expiresIn;
        this.userId = userId;
        this.organizationId = organizationId;
        this.organizationCode = organizationCode;
        this.ownerName = ownerName;
        this.role = role;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }

    public long getExpiresIn() {
        return expiresIn;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getOrganizationId() {
        return organizationId;
    }

    public String getOrganizationCode() {
        return organizationCode;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public String getRole() {
        return role;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
