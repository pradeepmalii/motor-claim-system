package com.mcs.motor_claim_system.user.service.impl;

import com.mcs.motor_claim_system.common.exception.EmailAlreadyExistsException;
import com.mcs.motor_claim_system.user.dto.request.UserRegistrationRequest;
import com.mcs.motor_claim_system.user.dto.response.UserResponse;
import com.mcs.motor_claim_system.user.entity.AccountStatus;
import com.mcs.motor_claim_system.user.entity.User;
import com.mcs.motor_claim_system.user.entity.UserRole;
import com.mcs.motor_claim_system.user.repository.UserRepository;
import com.mcs.motor_claim_system.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImplementation implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;


    @Override
    public UserResponse registerCustomer(UserRegistrationRequest request) {

        log.info("Customer registration requested for email: "+
                request.getEmail());

        if(userRepository.existsByEmail(request.getEmail())){
            throw new EmailAlreadyExistsException("Email is already registered");
        }

        User user = modelMapper.map(request, User.class);

        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        user.setRole(UserRole.CUSTOMER);
        user.setAccountStatus(AccountStatus.ACTIVE);

        User savedUser = userRepository.save(user);

        return modelMapper.map(savedUser, UserResponse.class);


    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        return modelMapper.map(user, UserResponse.class);

    }
}
