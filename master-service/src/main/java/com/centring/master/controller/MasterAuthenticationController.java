
package com.centring.master.controller;

import com.centring.master.dto.request.MasterChangePasswordRequest;
import com.centring.master.dto.request.MasterLoginRequest;
import com.centring.master.dto.request.MasterRefreshTokenRequest;
import com.centring.master.dto.response.MasterLoginPayload;
import com.centring.master.dto.response.MasterLoginResponse;
import com.centring.master.dto.response.MasterRefreshTokenResponse;
import com.centring.master.security.AuthCookieService;
import com.centring.master.security.JwtService;
import com.centring.master.service.MasterAuthenticationService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/masters")
public class MasterAuthenticationController {

    private final MasterAuthenticationService
            masterAuthenticationService;
    private final AuthCookieService authCookieService;
    private final JwtService jwtService;
    private static final Logger log =
            LoggerFactory.getLogger(MasterAuthenticationController.class);

    public MasterAuthenticationController(
            MasterAuthenticationService masterAuthenticationService, AuthCookieService authCookieService, JwtService jwtService) {

        this.masterAuthenticationService =
                masterAuthenticationService;
        this.authCookieService = authCookieService;
        this.jwtService = jwtService;
    }

    @PostMapping("/login")
    public ResponseEntity<MasterLoginPayload> login(
            @Valid @RequestBody MasterLoginRequest request,
            HttpServletResponse httpResponse) {

        MasterLoginResponse authResponse =
                masterAuthenticationService.login(request);

        authCookieService.setAuthCookies(
                httpResponse,
                authResponse.getAccessToken(),
                authResponse.getRefreshToken(),
                authResponse.getExpiresIn()
        );

        MasterLoginPayload payload = new MasterLoginPayload(
                authResponse.getExpiresIn(),
                authResponse.getUserId(),
                authResponse.getOrganizationId(),
                authResponse.getOrganizationCode(),
                authResponse.getOwnerName(),
                authResponse.getRole()
        );

        return ResponseEntity.ok(payload);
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

    @PostMapping("/auth/me")
    public ResponseEntity<MasterRefreshTokenResponse> validate(
            @Valid @RequestBody MasterRefreshTokenRequest request) {

        MasterRefreshTokenResponse response =
                masterAuthenticationService.refreshAccessToken(request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("auth/logout")
    public ResponseEntity<String> logout(
            @CookieValue(
                    value = "refreshToken",
                    required = false
            ) String refreshToken,
            HttpServletResponse httpResponse) {

        MasterRefreshTokenRequest request = new MasterRefreshTokenRequest(refreshToken);
        masterAuthenticationService.logout(request);
        authCookieService.clearAuthCookies(httpResponse);

        return ResponseEntity.ok("Logout successful");
    }

    @GetMapping("/auth/me")
    public ResponseEntity<?> getCurrentUser(
            Authentication authentication) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }

        UUID userId = (UUID) authentication.getPrincipal();
        UUID organizationId = (UUID) authentication.getDetails();

        return ResponseEntity.ok(
                Map.of(
                        "userId", userId,
                        "organizationId", organizationId,
                        "role", authentication.getAuthorities()
                )
        );
    }

}
