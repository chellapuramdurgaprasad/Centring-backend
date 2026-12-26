
package com.centring.master.dto.request;

import jakarta.validation.constraints.NotBlank;

public class MasterRefreshTokenRequest {

    @NotBlank(message = "Refresh token is required")
    private String refreshToken;

    public MasterRefreshTokenRequest(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
