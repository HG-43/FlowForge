package com.flowforge.service;

import com.flowforge.dto.request.LoginRequest;
import com.flowforge.dto.request.RegisterRequest;
import com.flowforge.dto.response.AuthResponse;
import com.flowforge.dto.response.UserResponse;
import com.flowforge.entity.User;
import com.flowforge.entity.enums.Role;
import com.flowforge.exception.BadRequestException;
import com.flowforge.repository.UserRepository;
import com.flowforge.security.UserPrincipal;
import com.flowforge.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }
        // Public registration is EMPLOYEE only; ADMIN is seeded, MANAGER is assigned by ADMIN
        if (request.getRole() != null && request.getRole() != Role.EMPLOYEE) {
            throw new BadRequestException("Public registration is available for EMPLOYEE accounts only");
        }
        Role role = Role.EMPLOYEE;
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .role(role)
                .active(true)
                .build();
        user = userRepository.save(user);
        UserPrincipal principal = new UserPrincipal(user);
        String token = jwtUtil.generateToken(principal);
        return AuthResponse.builder()
                .token(token)
                .user(UserResponse.from(user))
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        UserPrincipal principal = (UserPrincipal) auth.getPrincipal();
        String token = jwtUtil.generateToken(principal);
        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();
        return AuthResponse.builder()
                .token(token)
                .user(UserResponse.from(user))
                .build();
    }
}
