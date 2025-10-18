package com.revaztutarashvili.spotify.dto.response;

import com.revaztutarashvili.spotify.enums.Genre;
import com.revaztutarashvili.spotify.enums.Role;
import com.revaztutarashvili.spotify.enums.UserStatus;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class UserProfileResponse {
    private Long id;
    private String username;
    private String email;
    private Role role;
    private UserStatus status;
    private List<Genre> favoriteGenres;
    private LocalDateTime createdAt;
}