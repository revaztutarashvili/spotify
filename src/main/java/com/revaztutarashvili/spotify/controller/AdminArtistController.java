package com.revaztutarashvili.spotify.controller;

import com.revaztutarashvili.spotify.dto.response.AlbumResponse;
import com.revaztutarashvili.spotify.dto.response.SongResponse;
import com.revaztutarashvili.spotify.dto.response.UserProfileResponse;
import com.revaztutarashvili.spotify.service.AdminService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/artists")
public class AdminArtistController {

    private final AdminService adminService;

    public AdminArtistController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping
    public ResponseEntity<Page<UserProfileResponse>> getAllArtists(Pageable pageable) {
        return ResponseEntity.ok(adminService.getAllArtists(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserProfileResponse> getArtistById(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.getArtistById(id));
    }

    @GetMapping("/{artistId}/albums")
    public ResponseEntity<List<AlbumResponse>> getArtistAlbums(@PathVariable Long artistId) {
        return ResponseEntity.ok(adminService.getArtistAlbums(artistId));
    }

    @GetMapping("/{artistId}/songs")
    public ResponseEntity<List<SongResponse>> getArtistSongs(@PathVariable Long artistId) {
        return ResponseEntity.ok(adminService.getArtistSongs(artistId));
    }
}