package com.revaztutarashvili.spotify.dto.request;

import com.revaztutarashvili.spotify.enums.Genre;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SongRequest {

    @NotBlank(message = "Song name is required")
    private String name;

    @NotNull(message = "Genre is required")
    private Genre genre;

    @NotNull(message = "Album ID is required")
    private Long albumId;

    @NotNull(message = "Release date is required")
    private LocalDate releaseDate;

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 second")
    private Integer duration;
}