package com.revaztutarashvili.spotify.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class AlbumResponse {
    private Long id;
    private String name;
    private Long artistId;
    private String artistName;
    private LocalDate releaseDate;
    private String coverImage;
    private int songsCount;
    private List<SongResponse> songs;
}