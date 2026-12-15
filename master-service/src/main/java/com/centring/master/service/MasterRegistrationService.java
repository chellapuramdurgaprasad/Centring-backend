
package com.centring.master.service;

import com.centring.master.dto.request.MasterRegistrationRequest;
import com.centring.master.dto.response.MasterRegistrationResponse;

public interface MasterRegistrationService {

    MasterRegistrationResponse registerMaster(
            MasterRegistrationRequest request
    );
}
