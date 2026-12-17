
package com.centring.master.controller;

import com.centring.master.dto.request.MasterChangePasswordRequest;
import com.centring.master.dto.request.MasterLoginRequest;
import com.centring.master.dto.request.MasterRefreshTokenRequest;
import com.centring.master.dto.response.MasterLoginResponse;
import com.centring.master.dto.response.MasterRefreshTokenResponse;
import com.centring.master.service.MasterAuthenticationService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/masters")
public class MasterAuthenticationController {

    private final MasterAuthenticationService
            masterAuthenticationService;

    public MasterAuthenticationController(
            MasterAuthenticationService masterAuthenticationService) {

        this.masterAuthenticationService =
                masterAuthenticationService;
    }

    @PostMapping("/login")
    public ResponseEntity<MasterLoginResponse> login(
            @Valid @RequestBody MasterLoginRequest request) {

        MasterLoginResponse response =
                masterAuthenticationService.login(request);

        return ResponseEntity.ok(response);
    }


    @PatchMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @Valid @RequestBody MasterChangePasswordRequest request,
            Authentication authentication) {

        UUID userId = (UUID) authentication.getPrincipal();

        masterAuthenticationService.changePassword(userId, request);

        return ResponseEntity.ok("Password changed successfully");
    }

    @PostMapping("/refresh")
    public ResponseEntity<MasterRefreshTokenResponse> refreshAccessToken(
            @Valid @RequestBody MasterRefreshTokenRequest request) {

        MasterRefreshTokenResponse response =
                masterAuthenticationService.refreshAccessToken(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @Valid @RequestBody MasterRefreshTokenRequest request) {

        masterAuthenticationService.logout(request);

        return ResponseEntity.ok("Logout successful");
    }

}
