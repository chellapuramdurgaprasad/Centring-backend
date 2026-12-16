
package com.centring.master.controller;

import com.centring.master.dto.request.MasterProfileUpdateRequest;
import com.centring.master.dto.response.MasterProfileResponse;
import com.centring.master.service.MasterProfileService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/masters")
public class MasterProfileController {

    private final MasterProfileService masterProfileService;

    public MasterProfileController(
            MasterProfileService masterProfileService) {
        this.masterProfileService = masterProfileService;
    }

    @GetMapping("/profile")
    public ResponseEntity<MasterProfileResponse> getMasterProfile(
            Authentication authentication) {

        UUID userId = (UUID) authentication.getPrincipal();

        MasterProfileResponse profile =
                masterProfileService.getMasterProfile(userId);

        return ResponseEntity.ok(profile);
    }


    @PatchMapping("/profile")
    public ResponseEntity<MasterProfileResponse> updateMasterProfile(
            @RequestBody MasterProfileUpdateRequest request,
            Authentication authentication) {

        UUID userId = (UUID) authentication.getPrincipal();

        MasterProfileResponse updatedProfile =
                masterProfileService.updateMasterProfile(userId, request);

        return ResponseEntity.ok(updatedProfile);
    }

}
