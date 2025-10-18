package com.revaztutarashvili.spotify.controller;

import com.revaztutarashvili.spotify.dto.request.ChangePasswordRequest;
import com.revaztutarashvili.spotify.dto.request.PlaylistRequest;
import com.revaztutarashvili.spotify.dto.request.UpdateUserProfileRequest;
import com.revaztutarashvili.spotify.dto.response.PlaylistResponse;
import com.revaztutarashvili.spotify.dto.response.UserProfileResponse;
import com.revaztutarashvili.spotify.security.UserPrincipal;
import com.revaztutarashvili.spotify.service.PlaylistService;
import com.revaztutarashvili.spotify.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserService userService;
    private final PlaylistService playlistService;

    public UserController(UserService userService, PlaylistService playlistService) {
        this.userService = userService;
        this.playlistService = playlistService;
    }

    // --- User Profile Endpoints ---
    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> getUserProfile(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(userService.getUserProfile(currentUser));
    }

    @PutMapping("/profile")
    public ResponseEntity<UserProfileResponse> updateUserProfile(@AuthenticationPrincipal UserPrincipal currentUser, @Valid @RequestBody UpdateUserProfileRequest request) {
        return ResponseEntity.ok(userService.updateUserProfile(currentUser, request));
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(@AuthenticationPrincipal UserPrincipal currentUser, @Valid @RequestBody ChangePasswordRequest request) {
        return ResponseEntity.ok(userService.changePassword(currentUser, request));
    }

    // --- User's Playlist Endpoints ---
    @PostMapping("/playlists")
    public ResponseEntity<PlaylistResponse> createPlaylist(@Valid @RequestBody PlaylistRequest request, @AuthenticationPrincipal UserPrincipal currentUser) {
        return new ResponseEntity<>(playlistService.createPlaylist(request, currentUser), HttpStatus.CREATED);
    }

    @GetMapping("/playlists")
    public ResponseEntity<List<PlaylistResponse>> getUserPlaylists(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(playlistService.getUserPlaylists(currentUser));
    }

    @PutMapping("/playlists/{id}")
    public ResponseEntity<PlaylistResponse> updatePlaylist(@PathVariable Long id, @Valid @RequestBody PlaylistRequest request, @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(playlistService.updatePlaylist(id, request, currentUser));
    }

    @DeleteMapping("/playlists/{id}")
    public ResponseEntity<?> deletePlaylist(@PathVariable Long id, @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(playlistService.deletePlaylist(id, currentUser));
    }

    @PostMapping("/playlists/{playlistId}/songs/{songId}")
    public ResponseEntity<?> addSongToPlaylist(@PathVariable Long playlistId, @PathVariable Long songId, @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(playlistService.addSongToPlaylist(playlistId, songId, currentUser));
    }

    @DeleteMapping("/playlists/{playlistId}/songs/{songId}")
    public ResponseEntity<?> removeSongFromPlaylist(@PathVariable Long playlistId, @PathVariable Long songId, @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(playlistService.removeSongFromPlaylist(playlistId, songId, currentUser));
    }

    // --- Suggested Playlists Endpoint ---
    @GetMapping("/suggested-playlists")
    public ResponseEntity<List<PlaylistResponse>> getSuggestedPlaylists(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(playlistService.getSuggestedPlaylists(currentUser));
    }
}