package com.flowforge.service;

import com.flowforge.dto.request.UpdateProfileRequest;
import com.flowforge.dto.response.UserResponse;
import com.flowforge.entity.User;
import com.flowforge.entity.enums.Role;
import com.flowforge.exception.ForbiddenException;
import com.flowforge.exception.ResourceNotFoundException;
import com.flowforge.repository.UserRepository;
import com.flowforge.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public UserResponse getById(Long id) {
        return userRepository.findById(id)
                .map(UserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getAllActive() {
        return userRepository.findByActiveTrue().stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getEmployeesForAssignment() {
        return userRepository.findByRole(Role.EMPLOYEE).stream()
                .filter(User::isActive)
                .map(UserResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getByRole(Role role) {
        return userRepository.findByRole(role).stream()
                .map(UserResponse::from)
                .toList();
    }

    @Transactional
    public UserResponse updateOwnProfile(Long userId, UpdateProfileRequest request, UserPrincipal currentUser) {
        if (!currentUser.getId().equals(userId)) {
            throw new ForbiddenException("You can only update your own profile");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }
        return UserResponse.from(userRepository.save(user));
    }
}
