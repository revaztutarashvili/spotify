package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.dto.request.ChangePasswordRequest;
import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.enums.Role;
import com.revaztutarashvili.spotify.exception.ResourceNotFoundException;
import com.revaztutarashvili.spotify.exception.UnauthorizedException;
import com.revaztutarashvili.spotify.mapper.UserMapper;
import com.revaztutarashvili.spotify.repository.UserRepository;
import com.revaztutarashvili.spotify.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private UserPrincipal principal;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L); // <--- მთავარი შესწორება: ID-ის მინიჭება
        user.setRole(Role.USER);
        principal = UserPrincipal.create(user);
    }

    @Test
    @DisplayName("პროფილის წამოღება წარმატებით")
    void getUserProfile_Success() {
        // Arrange
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));

        // Act
        userService.getUserProfile(principal);

        // Assert
        verify(userMapper, times(1)).toUserProfileResponse(user);
    }

    @Test
    @DisplayName("პროფილის წამოღება - მომხმარებელი არ მოიძებნა")
    void getUserProfile_UserNotFound_ThrowsException() {
        // Arrange
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> userService.getUserProfile(principal));
    }

    @Test
    @DisplayName("პაროლის შეცვლა წარმატებით")
    void changePassword_Success() {
        // Arrange
        user.setPassword("encodedOldPassword");
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setOldPassword("oldPassword");
        request.setNewPassword("newPassword");

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("oldPassword", "encodedOldPassword")).thenReturn(true);
        when(passwordEncoder.encode("newPassword")).thenReturn("encodedNewPassword");

        // Act
        userService.changePassword(principal, request);

        // Assert
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("პაროლის შეცვლა - ძველი პაროლი არასწორია")
    void changePassword_IncorrectOldPassword_ThrowsException() {
        // Arrange
        user.setPassword("encodedOldPassword");
        ChangePasswordRequest request = new ChangePasswordRequest();
        request.setOldPassword("wrongOldPassword");

        when(userRepository.findById(anyLong())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongOldPassword", "encodedOldPassword")).thenReturn(false);

        // Act & Assert
        assertThrows(UnauthorizedException.class, () -> userService.changePassword(principal, request));
        verify(userRepository, never()).save(any(User.class));
    }
}