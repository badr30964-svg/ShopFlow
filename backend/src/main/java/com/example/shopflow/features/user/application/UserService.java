package com.example.shopflow.features.user.application;

import com.example.shopflow.features.user.domain.AppUser;
import com.example.shopflow.features.user.domain.Role;
import com.example.shopflow.features.user.infrastructure.AppUserRepository;
import com.example.shopflow.features.user.presentation.dto.ChangePasswordRequest;
import com.example.shopflow.features.user.presentation.dto.CreateUserRequest;
import com.example.shopflow.features.user.presentation.dto.UpdateUserRequest;
import com.example.shopflow.features.user.presentation.dto.UpdateUserStatusRequest;
import com.example.shopflow.features.user.presentation.dto.UserResponse;
import com.example.shopflow.shared.exception.BusinessException;
import com.example.shopflow.shared.exception.ResourceConflictException;
import com.example.shopflow.shared.exception.ResourceNotFoundException;
import com.example.shopflow.shared.response.PageResponse;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String email = request.email().trim().toLowerCase();
        if (appUserRepository.existsByEmail(email)) {
            throw new ResourceConflictException(
                    "A user with this email already exists"
            );
        }
        Role role = request.role() == null ? Role.CASHIER : request.role();
        AppUser user = new AppUser(
                request.fullName().trim(),
                email,
                passwordEncoder.encode(request.password()),
                role
        );
        return UserResponse.from(appUserRepository.save(user));
    }

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getUsers(int page, int size) {
        PageRequest pageRequest = PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "fullName")
        );
        return PageResponse.from(
                appUserRepository.findAll(pageRequest).map(UserResponse::from)
        );
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long id) {
        return UserResponse.from(findUser(id));
    }

    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request) {
        AppUser user = findUser(id);
        Role role = request.role() == null ? user.getRole() : request.role();
        user.updateProfile(request.fullName().trim(), role);
        return UserResponse.from(appUserRepository.save(user));
    }

    @Transactional
    public UserResponse updateStatus(
            Long id,
            UpdateUserStatusRequest request,
            Long actingUserId
    ) {
        AppUser user = findUser(id);
        boolean active = Boolean.TRUE.equals(request.active());
        if (!active && user.getId().equals(actingUserId)) {
            throw new BusinessException("You cannot deactivate your own account");
        }
        if (active) {
            user.activate();
        } else {
            user.deactivate();
        }
        return UserResponse.from(appUserRepository.save(user));
    }

    @Transactional
    public void changePassword(Long id, ChangePasswordRequest request) {
        AppUser user = findUser(id);
        user.changePassword(passwordEncoder.encode(request.password()));
        appUserRepository.save(user);
    }

    private AppUser findUser(Long id) {
        return appUserRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
