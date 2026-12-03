package com.mcs.motor_claim_system.user.service;

import com.mcs.motor_claim_system.user.dto.request.UserRegistrationRequest;
import com.mcs.motor_claim_system.user.dto.response.UserResponse;


public interface UserService {


    UserResponse registerCustomer(UserRegistrationRequest request);


    UserResponse getCurrentUser(String email);
}
