
package com.centring.master.service;

import com.centring.master.dto.request.MasterProfileUpdateRequest;
import com.centring.master.dto.response.MasterProfileResponse;

import java.util.UUID;

public interface MasterProfileService {

    MasterProfileResponse getMasterProfile(UUID userId);

    MasterProfileResponse updateMasterProfile(
            UUID userId,
            MasterProfileUpdateRequest request
    );
}
