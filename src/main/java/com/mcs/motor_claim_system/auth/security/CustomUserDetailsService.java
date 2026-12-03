
package com.mcs.motor_claim_system.auth.security;

import com.mcs.motor_claim_system.user.entity.User;
import com.mcs.motor_claim_system.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found with email: " + email
                        )
                );

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities(
                        new SimpleGrantedAuthority(
                                "ROLE_" + user.getRole().name()
                        )
                )
                .accountLocked(
                        user.getAccountStatus() == com.mcs.motor_claim_system.user.entity.AccountStatus.BLOCKED
                )
                .disabled(
                        user.getAccountStatus() != com.mcs.motor_claim_system.user.entity.AccountStatus.ACTIVE
                )
                .build();
    }
}
