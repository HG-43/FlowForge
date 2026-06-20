package com.flowforge.service;

import com.flowforge.dto.request.SystemSettingRequest;
import com.flowforge.dto.request.UpdateUserRoleRequest;
import com.flowforge.dto.response.AnalyticsResponse;
import com.flowforge.dto.response.UserResponse;
import com.flowforge.entity.SystemSetting;
import com.flowforge.entity.User;
import com.flowforge.entity.enums.Role;
import com.flowforge.exception.BadRequestException;
import com.flowforge.exception.ForbiddenException;
import com.flowforge.exception.ResourceNotFoundException;
import com.flowforge.repository.SystemSettingRepository;
import com.flowforge.repository.UserRepository;
import com.flowforge.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final SystemSettingRepository systemSettingRepository;
    private final AuditService auditService;
    private final AnalyticsService analyticsService;

    @Transactional(readOnly = true)
    public List<UserResponse> listAllUsers() {
        return userRepository.findAll().stream().map(UserResponse::from).toList();
    }

    @Transactional
    public UserResponse updateUserRole(Long userId, UpdateUserRoleRequest request, UserPrincipal admin) {
        if (request.getRole() == Role.ADMIN) {
            throw new BadRequestException("Cannot assign ADMIN role through this endpoint");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() == Role.ADMIN) {
            throw new ForbiddenException("Cannot change role of an ADMIN user");
        }
        if (user.getId().equals(admin.getId())) {
            throw new BadRequestException("Cannot change your own role");
        }
        Role previous = user.getRole();
        user.setRole(request.getRole());
        user = userRepository.save(user);
        auditService.log("ROLE_CHANGE",
                "Changed role from " + previous + " to " + request.getRole() + " for " + user.getEmail(),
                "USER", user.getId());
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse setUserActive(Long userId, boolean active, UserPrincipal admin) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() == Role.ADMIN) {
            throw new ForbiddenException("Cannot suspend an ADMIN account");
        }
        if (user.getId().equals(admin.getId())) {
            throw new BadRequestException("Cannot suspend your own account");
        }
        user.setActive(active);
        user = userRepository.save(user);
        auditService.log(active ? "USER_ACTIVATED" : "USER_SUSPENDED",
                (active ? "Activated " : "Suspended ") + user.getEmail(),
                "USER", user.getId());
        return UserResponse.from(user);
    }

    @Transactional(readOnly = true)
    public AnalyticsResponse getPlatformAnalytics() {
        return analyticsService.getPlatformAnalytics();
    }

    @Transactional(readOnly = true)
    public Map<String, String> getSettings() {
        Map<String, String> settings = new LinkedHashMap<>();
        systemSettingRepository.findAll().forEach(s -> settings.put(s.getSettingKey(), s.getSettingValue()));
        return settings;
    }

    @Transactional
    public Map<String, String> updateSetting(String key, SystemSettingRequest request) {
        SystemSetting setting = systemSettingRepository.findById(key).orElseGet(() ->
                SystemSetting.builder().settingKey(key).build());
        setting.setSettingValue(request.getValue());
        setting.setUpdatedAt(Instant.now());
        systemSettingRepository.save(setting);
        auditService.log("SETTING_UPDATE", "Updated setting: " + key, "SETTING", null);
        return getSettings();
    }
}
