package com.mcs.motor_claim_system.user.dto.response;

import com.mcs.motor_claim_system.user.entity.AccountStatus;
import com.mcs.motor_claim_system.user.entity.UserRole;
import lombok.Data;

@Data
public class UserResponse {

    private Long id;
    private String fullName;
    private String email;
    private String phone;
    private String location;
    private UserRole role;
    private AccountStatus accountStatus;
}
