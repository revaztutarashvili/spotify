package com.revaztutarashvili.spotify.service;

import com.revaztutarashvili.spotify.dto.request.ChangePasswordRequest;
import com.revaztutarashvili.spotify.dto.request.UpdateUserProfileRequest;
import com.revaztutarashvili.spotify.dto.response.MessageResponse;
import com.revaztutarashvili.spotify.dto.response.UserProfileResponse;
import com.revaztutarashvili.spotify.security.UserPrincipal;

public interface UserService {
    UserProfileResponse getUserProfile(UserPrincipal currentUser);
    UserProfileResponse updateUserProfile(UserPrincipal currentUser, UpdateUserProfileRequest updateUserProfileRequest);
    MessageResponse changePassword(UserPrincipal currentUser, ChangePasswordRequest changePasswordRequest);
}