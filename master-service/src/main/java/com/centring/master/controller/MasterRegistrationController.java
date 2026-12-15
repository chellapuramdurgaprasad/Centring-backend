
package com.centring.master.controller;

import com.centring.master.dto.request.MasterRegistrationRequest;
import com.centring.master.dto.response.MasterRegistrationResponse;
import com.centring.master.service.MasterRegistrationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/masters")
public class MasterRegistrationController {

    private final MasterRegistrationService registrationService;

    public MasterRegistrationController(
            MasterRegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<MasterRegistrationResponse> registerMaster(
            @Valid @RequestBody MasterRegistrationRequest request) {

        MasterRegistrationResponse response =
                registrationService.registerMaster(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
