package com.revaztutarashvili.spotify.service;

import com.revaztutarashvili.spotify.dto.request.ArtistRegistrationRequest;
import com.revaztutarashvili.spotify.dto.request.EmailVerificationRequest;
import com.revaztutarashvili.spotify.dto.request.LoginRequest;
import com.revaztutarashvili.spotify.dto.request.UserRegistrationRequest;
import com.revaztutarashvili.spotify.dto.response.LoginResponse;
import com.revaztutarashvili.spotify.dto.response.MessageResponse;

public interface AuthService {
    MessageResponse registerUser(UserRegistrationRequest registrationRequest);
    MessageResponse registerArtist(ArtistRegistrationRequest registrationRequest);
    MessageResponse verifyEmail(EmailVerificationRequest verificationRequest);
    LoginResponse loginUser(LoginRequest loginRequest);
}