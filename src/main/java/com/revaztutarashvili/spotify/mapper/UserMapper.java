package com.revaztutarashvili.spotify.mapper;

import com.revaztutarashvili.spotify.dto.response.UserProfileResponse;
import com.revaztutarashvili.spotify.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserProfileResponse toUserProfileResponse(User user) {
        if (user == null) {
            return null;
        }

        UserProfileResponse response = new UserProfileResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        response.setFavoriteGenres(user.getFavoriteGenres());
        response.setCreatedAt(user.getCreatedAt());

        return response;
    }
}