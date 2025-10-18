package com.revaztutarashvili.spotify.controller;

import com.revaztutarashvili.spotify.dto.response.SongResponse;
import com.revaztutarashvili.spotify.security.UserPrincipal;
import com.revaztutarashvili.spotify.service.SongService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/songs")
public class SongController {

    private final SongService songService;

    public SongController(SongService songService) {
        this.songService = songService;
    }

    @GetMapping("/search")
    public ResponseEntity<List<SongResponse>> searchSongs(@RequestParam(required = false) String name,
                                                          @RequestParam(required = false) String artist) {
        return ResponseEntity.ok(songService.searchSongs(name, artist));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SongResponse> getSongById(@PathVariable Long id) {
        return ResponseEntity.ok(songService.getSongById(id));
    }

    @PostMapping("/{id}/play") // Changed to POST as it creates a resource (listen history)
    public ResponseEntity<SongResponse> playSong(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(songService.playSong(id, currentUser));
    }
}