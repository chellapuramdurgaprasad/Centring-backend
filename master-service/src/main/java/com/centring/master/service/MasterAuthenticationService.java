
package com.centring.master.service;

import com.centring.master.dto.request.MasterChangePasswordRequest;
import com.centring.master.dto.request.MasterLoginRequest;
import com.centring.master.dto.request.MasterRefreshTokenRequest;
import com.centring.master.dto.response.MasterLoginResponse;
import com.centring.master.dto.response.MasterRefreshTokenResponse;

import java.util.UUID;

public interface MasterAuthenticationService {

    MasterLoginResponse login(MasterLoginRequest request);

    void changePassword(UUID userId, MasterChangePasswordRequest request);

    MasterRefreshTokenResponse refreshAccessToken(MasterRefreshTokenRequest request);

    void logout(MasterRefreshTokenRequest request);
}
