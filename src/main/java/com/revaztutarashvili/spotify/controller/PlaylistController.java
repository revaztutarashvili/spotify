package com.revaztutarashvili.spotify.controller;

import com.revaztutarashvili.spotify.dto.response.PlaylistResponse;
import com.revaztutarashvili.spotify.service.PlaylistService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/playlists")
public class PlaylistController {

    private final PlaylistService playlistService;

    public PlaylistController(PlaylistService playlistService) {
        this.playlistService = playlistService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlaylistResponse> getPublicPlaylist(@PathVariable Long id) {
        // This service method fetches a playlist without an ownership check.
        // Access control is managed at the SecurityConfig level.
        return ResponseEntity.ok(playlistService.getPlaylistById(id));
    }
}