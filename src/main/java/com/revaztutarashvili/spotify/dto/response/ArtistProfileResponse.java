package com.revaztutarashvili.spotify.dto.response;

import com.revaztutarashvili.spotify.enums.Genre;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ArtistProfileResponse {
    private Long id;
    private String username;
    private String bio;
    private int albumsCount;
    private int songsCount;
    private Long monthlyListeners;
    private List<Genre> topGenres;
    private List<SongResponse> topSongs;
    private List<ArtistSuggestionResponse> similarArtists;
}