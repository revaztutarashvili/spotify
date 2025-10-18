package com.revaztutarashvili.spotify.dto.request;

import com.revaztutarashvili.spotify.enums.Genre;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ArtistRegistrationRequest {

    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 20, message = "Username must be between 3 and 20 characters")
    private String username;

    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 6, max = 40, message = "Password must be between 6 and 40 characters")
    private String password;

    @Size(max = 500, message = "Bio cannot be longer than 500 characters")
    private String bio;

    @NotNull(message = "Favorite genres are required")
    @Size(min = 1, message = "You must select at least 1 favorite genre")
    private List<Genre> favoriteGenres;
}