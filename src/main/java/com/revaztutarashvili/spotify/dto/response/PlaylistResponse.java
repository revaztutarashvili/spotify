package com.revaztutarashvili.spotify.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class PlaylistResponse {
    private Long id;
    private String name;
    private Long userId;
    private String username;
    private boolean isPublic;
    private int songsCount;
    private LocalDateTime createdAt;
    private List<SongResponse> songs;
}