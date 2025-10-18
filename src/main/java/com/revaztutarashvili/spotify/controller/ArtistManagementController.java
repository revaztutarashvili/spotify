package com.revaztutarashvili.spotify.controller;

import com.revaztutarashvili.spotify.dto.request.AlbumRequest;
import com.revaztutarashvili.spotify.dto.request.SongRequest;
import com.revaztutarashvili.spotify.dto.response.AlbumResponse;
import com.revaztutarashvili.spotify.dto.response.MessageResponse;
import com.revaztutarashvili.spotify.dto.response.SongResponse;
import com.revaztutarashvili.spotify.security.UserPrincipal;
import com.revaztutarashvili.spotify.service.ArtistService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/artist")
public class ArtistManagementController {

    private final ArtistService artistService;

    public ArtistManagementController(ArtistService artistService) {
        this.artistService = artistService;
    }

    // --- Album Management ---
    @PostMapping("/albums")
    public ResponseEntity<AlbumResponse> createAlbum(@Valid @RequestBody AlbumRequest request, @AuthenticationPrincipal UserPrincipal currentUser) {
        return new ResponseEntity<>(artistService.createAlbum(request, currentUser), HttpStatus.CREATED);
    }

    @GetMapping("/albums")
    public ResponseEntity<List<AlbumResponse>> getMyAlbums(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(artistService.getMyAlbums(currentUser));
    }

    @PutMapping("/albums/{id}")
    public ResponseEntity<AlbumResponse> updateAlbum(@PathVariable Long id, @Valid @RequestBody AlbumRequest request, @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(artistService.updateAlbum(id, request, currentUser));
    }

    @DeleteMapping("/albums/{id}")
    public ResponseEntity<MessageResponse> deleteAlbum(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(artistService.deleteAlbum(id, currentUser));
    }

    // --- Song Management ---
    @PostMapping("/songs")
    public ResponseEntity<SongResponse> createSong(@Valid @RequestBody SongRequest request, @AuthenticationPrincipal UserPrincipal currentUser) {
        return new ResponseEntity<>(artistService.createSong(request, currentUser), HttpStatus.CREATED);
    }

    @GetMapping("/songs")
    public ResponseEntity<List<SongResponse>> getMySongs(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(artistService.getMySongs(currentUser));
    }

    @PutMapping("/songs/{id}")
    public ResponseEntity<SongResponse> updateSong(@PathVariable Long id, @Valid @RequestBody SongRequest request, @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(artistService.updateSong(id, request, currentUser));
    }

    @DeleteMapping("/songs/{id}")
    public ResponseEntity<MessageResponse> deleteSong(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(artistService.deleteSong(id, currentUser));
    }
}