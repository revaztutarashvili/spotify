package com.revaztutarashvili.spotify.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmailVerificationRequest {

    @NotBlank(message = "Token is required")
    @Size(min = 6, max = 6, message = "Token must be 6 digits")
    private String token;
}