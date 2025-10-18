package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.dto.request.UserRegistrationRequest;
import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.exception.UserAlreadyExistsException;
import com.revaztutarashvili.spotify.repository.EmailVerificationTokenRepository;
import com.revaztutarashvili.spotify.repository.UserRepository;
import com.revaztutarashvili.spotify.security.JwtTokenProvider;
import com.revaztutarashvili.spotify.service.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private EmailVerificationTokenRepository tokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtTokenProvider jwtTokenProvider;
    @Mock
    private EmailService emailService;

    private AuthServiceImpl authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(
                userRepository,
                tokenRepository,
                passwordEncoder,
                authenticationManager,
                jwtTokenProvider,
                emailService,
                86400000L
        );
    }

    @Test
    @DisplayName("მომხმარებლის რეგისტრაცია წარმატებით")
    void registerUser_Success() {
        // Arrange
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setUsername("testuser");
        request.setEmail("test@test.com");
        request.setPassword("password123");

        // --- მთავარი შესწორება აქ არის ---
        User userToSave = new User();
        userToSave.setEmail(request.getEmail()); // ვანიჭებთ იმეილს
        // ------------------------------------

        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encodedPassword");
        // --- და save-ს ვაბრუნებინებთ გამზადებულ ობიექტს ---
        when(userRepository.save(any(User.class))).thenReturn(userToSave);
        // ----------------------------------------------------
        doNothing().when(emailService).sendVerificationEmail(anyString(), anyString());

        // Act
        authService.registerUser(request);

        // Assert
        verify(userRepository, times(1)).save(any(User.class));
        verify(emailService, times(1)).sendVerificationEmail(eq("test@test.com"), anyString());
    }

    @Test
    @DisplayName("მომხმარებლის რეგისტრაცია - იუზერნეიმი დაკავებულია")
    void registerUser_UsernameExists_ThrowsException() {
        // Arrange
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setUsername("testuser");
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> authService.registerUser(request));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("მომხმარებლის რეგისტრაცია - იმეილი დაკავებულია")
    void registerUser_EmailExists_ThrowsException() {
        // Arrange
        UserRegistrationRequest request = new UserRegistrationRequest();
        request.setEmail("test@test.com");
        when(userRepository.existsByEmail("test@test.com")).thenReturn(true);

        // Act & Assert
        assertThrows(UserAlreadyExistsException.class, () -> authService.registerUser(request));
        verify(userRepository, never()).save(any(User.class));
    }
}