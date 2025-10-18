package com.revaztutarashvili.spotify.controller;

import com.revaztutarashvili.spotify.dto.request.AlbumRequest;
import com.revaztutarashvili.spotify.dto.request.SongRequest;
import com.revaztutarashvili.spotify.dto.response.AlbumResponse;
import com.revaztutarashvili.spotify.dto.response.MessageResponse;
import com.revaztutarashvili.spotify.dto.response.SongResponse;
import com.revaztutarashvili.spotify.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminContentController {

    private final AdminService adminService;

    public AdminContentController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PutMapping("/albums/{id}")
    public ResponseEntity<AlbumResponse> updateAlbum(@PathVariable Long id, @Valid @RequestBody AlbumRequest request) {
        return ResponseEntity.ok(adminService.updateArtistAlbum(id, request));
    }

    @DeleteMapping("/albums/{id}")
    public ResponseEntity<MessageResponse> deleteAlbum(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.deleteArtistAlbum(id));
    }

    @PutMapping("/songs/{id}")
    public ResponseEntity<SongResponse> updateSong(@PathVariable Long id, @Valid @RequestBody SongRequest request) {
        return ResponseEntity.ok(adminService.updateArtistSong(id, request));
    }

    @DeleteMapping("/songs/{id}")
    public ResponseEntity<MessageResponse> deleteSong(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.deleteArtistSong(id));
    }
}