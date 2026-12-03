package com.mcs.motor_claim_system.user.controller;

import com.mcs.motor_claim_system.user.dto.request.UserRegistrationRequest;
import com.mcs.motor_claim_system.user.dto.response.UserResponse;
import com.mcs.motor_claim_system.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUser(
            @Valid @RequestBody UserRegistrationRequest request){

        UserResponse response =
                userService.registerCustomer(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);

    }

    @PreAuthorize("hasAnyRole('CUSTOMER', 'APPROVER', 'ADMIN')")
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            Authentication authentication) {

        UserResponse response =
                userService.getCurrentUser(authentication.getName());

        return ResponseEntity.ok(response);
    }


}
