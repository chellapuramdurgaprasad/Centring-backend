
package com.centring.master.service;

import com.centring.master.dto.request.MasterLoginRequest;
import com.centring.master.dto.response.MasterLoginResponse;

public interface MasterAuthenticationService {

    MasterLoginResponse login(MasterLoginRequest request);
}
