package com.revaztutarashvili.spotify.dto.request;

import com.revaztutarashvili.spotify.enums.Genre;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UpdateUserProfileRequest {

    @Email(message = "Email should be valid")
    private String email;

    @NotNull(message = "Favorite genres are required")
    @Size(min = 3, max = 3, message = "You must select exactly 3 favorite genres")
    private List<Genre> favoriteGenres;
}