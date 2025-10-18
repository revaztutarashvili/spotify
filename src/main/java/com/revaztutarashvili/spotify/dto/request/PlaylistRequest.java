package com.revaztutarashvili.spotify.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PlaylistRequest {

    @NotBlank(message = "Playlist name is required")
    private String name;

    @NotNull(message = "Public status is required")
    private Boolean isPublic;
}