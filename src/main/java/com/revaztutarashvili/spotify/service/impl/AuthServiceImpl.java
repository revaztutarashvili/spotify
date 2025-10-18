package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.dto.request.ArtistRegistrationRequest;
import com.revaztutarashvili.spotify.dto.request.EmailVerificationRequest;
import com.revaztutarashvili.spotify.dto.request.LoginRequest;
import com.revaztutarashvili.spotify.dto.request.UserRegistrationRequest;
import com.revaztutarashvili.spotify.dto.response.LoginResponse;
import com.revaztutarashvili.spotify.dto.response.MessageResponse;
import com.revaztutarashvili.spotify.entity.EmailVerificationToken;
import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.enums.Role;
import com.revaztutarashvili.spotify.enums.UserStatus;
import com.revaztutarashvili.spotify.exception.InvalidVerificationTokenException;
import com.revaztutarashvili.spotify.exception.ResourceNotFoundException;
import com.revaztutarashvili.spotify.exception.UserAlreadyExistsException;
import com.revaztutarashvili.spotify.repository.EmailVerificationTokenRepository;
import com.revaztutarashvili.spotify.repository.UserRepository;
import com.revaztutarashvili.spotify.security.JwtTokenProvider;
import com.revaztutarashvili.spotify.security.UserPrincipal;
import com.revaztutarashvili.spotify.service.AuthService;
import com.revaztutarashvili.spotify.service.EmailService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final EmailVerificationTokenRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final EmailService emailService;
    private final long jwtExpirationInMs;

    public AuthServiceImpl(UserRepository userRepository,
                           EmailVerificationTokenRepository tokenRepository,
                           PasswordEncoder passwordEncoder,
                           AuthenticationManager authenticationManager,
                           JwtTokenProvider jwtTokenProvider,
                           EmailService emailService,
                           @Value("${jwt.expiration}") long jwtExpirationInMs) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.emailService = emailService;
        this.jwtExpirationInMs = jwtExpirationInMs;
    }

    @Override
    @Transactional
    public MessageResponse registerUser(UserRegistrationRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username is already taken!");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email Address already in use!");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);
        user.setStatus(UserStatus.PENDING);
        user.setFavoriteGenres(request.getFavoriteGenres());

        User savedUser = userRepository.save(user);
        generateAndSendVerificationToken(savedUser);

        return new MessageResponse("User registered successfully! Please check your email for verification code.");
    }

    @Override
    @Transactional
    public MessageResponse registerArtist(ArtistRegistrationRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UserAlreadyExistsException("Username is already taken!");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email Address already in use!");
        }

        User artist = new User();
        artist.setUsername(request.getUsername());
        artist.setEmail(request.getEmail());
        artist.setPassword(passwordEncoder.encode(request.getPassword()));
        artist.setRole(Role.ARTIST);
        artist.setStatus(UserStatus.PENDING);
        artist.setFavoriteGenres(request.getFavoriteGenres());
        // artist.setBio(request.getBio()); // Assuming bio is a field in User entity

        User savedArtist = userRepository.save(artist);
        generateAndSendVerificationToken(savedArtist);

        return new MessageResponse("Artist registered successfully! Please check your email for verification code.");
    }

    @Override
    @Transactional
    public MessageResponse verifyEmail(EmailVerificationRequest request) {
        EmailVerificationToken token = tokenRepository.findByToken(request.getToken())
                .orElseThrow(() -> new InvalidVerificationTokenException("Invalid verification token."));

        if (token.isVerified() || token.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new InvalidVerificationTokenException("Token is invalid, expired, or already used.");
        }

        User user = token.getUser();
        if (user == null) {
            throw new ResourceNotFoundException("User not found for this token.");
        }

        user.setStatus(UserStatus.ACTIVE);
        token.setVerified(true);

        userRepository.save(user);
        tokenRepository.save(token);

        return new MessageResponse("Email verified successfully. You can now login.");
    }

    @Override
    public LoginResponse loginUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginRequest.getUsername(),
                        loginRequest.getPassword()
                )
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtTokenProvider.generateToken(authentication);

        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        LoginResponse response = new LoginResponse();
        response.setToken(jwt);
        response.setUsername(userPrincipal.getUsername());
        response.setRole(userPrincipal.getAuthorities().iterator().next().getAuthority().replace("ROLE_", ""));
        response.setExpiresIn(jwtExpirationInMs);
        return response;
    }

    private void generateAndSendVerificationToken(User user) {
        String tokenValue = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));
        EmailVerificationToken verificationToken = new EmailVerificationToken();
        verificationToken.setToken(tokenValue);
        verificationToken.setUser(user);
        verificationToken.setExpiresAt(LocalDateTime.now().plusHours(24));
        tokenRepository.save(verificationToken);

        emailService.sendVerificationEmail(user.getEmail(), tokenValue);
    }
}