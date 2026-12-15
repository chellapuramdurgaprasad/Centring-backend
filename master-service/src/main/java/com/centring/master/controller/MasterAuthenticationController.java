
package com.centring.master.controller;

import com.centring.master.dto.request.MasterLoginRequest;
import com.centring.master.dto.response.MasterLoginResponse;
import com.centring.master.service.MasterAuthenticationService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
}
