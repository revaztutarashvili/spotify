package com.revaztutarashvili.spotify.service;

public interface EmailService {
    void sendVerificationEmail(String to, String token);
}