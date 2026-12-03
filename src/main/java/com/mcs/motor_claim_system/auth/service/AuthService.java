package com.mcs.motor_claim_system.auth.service;

import com.mcs.motor_claim_system.auth.dto.request.LoginRequest;
import com.mcs.motor_claim_system.auth.dto.response.LoginResponse;

public interface AuthService {


    LoginResponse login(LoginRequest request);
}
