package com.example.shopflow.features.user;

import com.example.shopflow.features.user.application.UserService;
import com.example.shopflow.features.user.domain.AppUser;
import com.example.shopflow.features.user.domain.Role;
import com.example.shopflow.features.user.infrastructure.AppUserRepository;
import com.example.shopflow.features.user.presentation.dto.ChangePasswordRequest;
import com.example.shopflow.features.user.presentation.dto.CreateUserRequest;
import com.example.shopflow.features.user.presentation.dto.UpdateUserStatusRequest;
import com.example.shopflow.features.user.presentation.dto.UserResponse;
import com.example.shopflow.shared.exception.BusinessException;
import com.example.shopflow.shared.exception.ResourceConflictException;
import com.example.shopflow.shared.exception.ResourceNotFoundException;
import com.example.shopflow.shared.response.PageResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(appUserRepository, passwordEncoder);
    }

    @Test
    void shouldCreateUserWithCashierRoleByDefault() {
        when(appUserRepository.existsByEmail("cashier@shopflow.test"))
                .thenReturn(false);
        when(passwordEncoder.encode("Password123"))
                .thenReturn("encoded-password");
        when(appUserRepository.save(any(AppUser.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = userService.createUser(new CreateUserRequest(
                "New Cashier",
                "  Cashier@ShopFlow.test ",
                "Password123",
                null
        ));

        assertEquals("cashier@shopflow.test", response.email());
        assertEquals(Role.CASHIER, response.role());
        assertTrue(response.active());
    }

    @Test
    void shouldRejectDuplicateEmailWhenCreatingUser() {
        when(appUserRepository.existsByEmail("manager@shopflow.test"))
                .thenReturn(true);

        assertThrows(ResourceConflictException.class, () -> userService.createUser(
                new CreateUserRequest(
                        "Manager",
                        "manager@shopflow.test",
                        "Password123",
                        Role.MANAGER
                )
        ));

        verify(appUserRepository, never()).save(any(AppUser.class));
    }

    @Test
    void shouldReturnPagedUsers() {
        AppUser user = new AppUser(
                "Ahmed Badr",
                "ahmed@shopflow.test",
                "hash",
                Role.MANAGER
        );
        when(appUserRepository.findAll(any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(user)));

        PageResponse<UserResponse> page = userService.getUsers(0, 20);

        assertEquals(1, page.content().size());
        assertEquals(1, page.totalElements());
        assertEquals("Ahmed Badr", page.content().getFirst().fullName());
    }

    @Test
    void shouldRejectDeactivatingOwnAccount() {
        AppUser user = mock(AppUser.class);
        when(user.getId()).thenReturn(5L);
        when(appUserRepository.findById(5L)).thenReturn(Optional.of(user));

        assertThrows(BusinessException.class, () -> userService.updateStatus(
                5L,
                new UpdateUserStatusRequest(false),
                5L
        ));
    }

    @Test
    void shouldDeactivateAnotherUser() {
        AppUser user = mock(AppUser.class);
        when(user.getId()).thenReturn(7L);
        when(appUserRepository.findById(7L)).thenReturn(Optional.of(user));
        when(appUserRepository.save(user)).thenReturn(user);

        userService.updateStatus(7L, new UpdateUserStatusRequest(false), 5L);

        verify(user).deactivate();
    }

    @Test
    void shouldChangePasswordWithEncodedValue() {
        AppUser user = mock(AppUser.class);
        when(appUserRepository.findById(3L)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("NewPassword123")).thenReturn("new-hash");

        userService.changePassword(3L, new ChangePasswordRequest("NewPassword123"));

        verify(user).changePassword("new-hash");
    }

    @Test
    void shouldThrowWhenUserDoesNotExist() {
        when(appUserRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getUser(99L));
    }
}
