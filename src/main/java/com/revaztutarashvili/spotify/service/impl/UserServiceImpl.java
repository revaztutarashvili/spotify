package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.dto.request.ChangePasswordRequest;
import com.revaztutarashvili.spotify.dto.request.UpdateUserProfileRequest;
import com.revaztutarashvili.spotify.dto.response.MessageResponse;
import com.revaztutarashvili.spotify.dto.response.UserProfileResponse;
import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.exception.ResourceNotFoundException;
import com.revaztutarashvili.spotify.exception.UnauthorizedException;
import com.revaztutarashvili.spotify.exception.UserAlreadyExistsException;
import com.revaztutarashvili.spotify.mapper.UserMapper;
import com.revaztutarashvili.spotify.repository.UserRepository;
import com.revaztutarashvili.spotify.security.UserPrincipal;
import com.revaztutarashvili.spotify.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getUserProfile(UserPrincipal currentUser) {
        User user = getUserFromPrincipal(currentUser);
        return userMapper.toUserProfileResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateUserProfile(UserPrincipal currentUser, UpdateUserProfileRequest request) {
        User user = getUserFromPrincipal(currentUser);

        // Check if the new email is provided and different from the current one
        if (request.getEmail() != null && !request.getEmail().equalsIgnoreCase(user.getEmail())) {
            // Check if the new email is already in use by another user
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new UserAlreadyExistsException("Email address is already in use.");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getFavoriteGenres() != null) {
            user.setFavoriteGenres(request.getFavoriteGenres());
        }

        User updatedUser = userRepository.save(user);
        return userMapper.toUserProfileResponse(updatedUser);
    }

    @Override
    @Transactional
    public MessageResponse changePassword(UserPrincipal currentUser, ChangePasswordRequest request) {
        User user = getUserFromPrincipal(currentUser);

        // Verify the old password
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            throw new UnauthorizedException("Incorrect old password.");
        }

        // Encode and set the new password
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        return new MessageResponse("Password changed successfully.");
    }

    private User getUserFromPrincipal(UserPrincipal principal) {
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + principal.getId()));
    }
}