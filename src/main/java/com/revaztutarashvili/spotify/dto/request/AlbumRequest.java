package com.revaztutarashvili.spotify.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AlbumRequest {

    @NotBlank(message = "Album name is required")
    private String name;

    @NotNull(message = "Release date is required")
    private LocalDate releaseDate;

    private String coverImage;
}