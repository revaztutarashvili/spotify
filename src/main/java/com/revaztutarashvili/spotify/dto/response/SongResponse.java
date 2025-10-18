package com.revaztutarashvili.spotify.dto.response;

import com.revaztutarashvili.spotify.enums.Genre;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SongResponse {
    private Long id;
    private String name;
    private Genre genre;
    private Long albumId;
    private String albumName;
    private Long artistId;
    private String artistName;
    private LocalDate releaseDate;
    private Integer duration;
    private Long listenCount;
}