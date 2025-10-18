package com.revaztutarashvili.spotify.dto.response;

import com.revaztutarashvili.spotify.enums.Genre;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ArtistSuggestionResponse {
    private Long id;
    private String username;
    private List<Genre> topGenres;
}