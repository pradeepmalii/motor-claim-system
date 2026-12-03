package com.mcs.motor_claim_system.auth.service.impl;

import com.mcs.motor_claim_system.auth.dto.request.LoginRequest;
import com.mcs.motor_claim_system.auth.dto.response.LoginResponse;
import com.mcs.motor_claim_system.auth.security.JwtService;
import com.mcs.motor_claim_system.auth.service.AuthService;
import com.mcs.motor_claim_system.user.entity.AccountStatus;
import com.mcs.motor_claim_system.user.entity.User;
import com.mcs.motor_claim_system.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImplementation implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;


    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() ->
                        new BadCredentialsException("Invalid email or password"));

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new DisabledException("Account is not active");
        }

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash())) {

            throw new BadCredentialsException("Invalid email or password");
        }

        String token = jwtService.generateToken(
                user.getId(),
                user.getEmail(),
                user.getRole().name()
        );

        log.info("User logged in successfully. User ID: {}", user.getId());

        return LoginResponse.builder()
                .accessToken(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();

    }
}
