package com.revaztutarashvili.spotify.controller;

import com.revaztutarashvili.spotify.dto.response.AlbumResponse;
import com.revaztutarashvili.spotify.dto.response.ArtistProfileResponse;
import com.revaztutarashvili.spotify.dto.response.SongResponse;
import com.revaztutarashvili.spotify.dto.response.UserProfileResponse;
import com.revaztutarashvili.spotify.mapper.UserMapper;
import com.revaztutarashvili.spotify.repository.UserRepository;
import com.revaztutarashvili.spotify.service.AlbumService;
import com.revaztutarashvili.spotify.service.ArtistService;
import com.revaztutarashvili.spotify.service.SongService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/artists")
public class ArtistController {

    private final ArtistService artistService;
    private final AlbumService albumService;
    private final SongService songService;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public ArtistController(ArtistService artistService, AlbumService albumService, SongService songService, UserRepository userRepository, UserMapper userMapper) {
        this.artistService = artistService;
        this.albumService = albumService;
        this.songService = songService;
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @GetMapping("/{id}")
    public ResponseEntity<ArtistProfileResponse> getArtistProfile(@PathVariable Long id) {
        return ResponseEntity.ok(artistService.getArtistProfile(id));
    }

    @GetMapping("/{id}/albums")
    public ResponseEntity<List<AlbumResponse>> getArtistAlbums(@PathVariable Long id) {
        return ResponseEntity.ok(albumService.getAlbumsByArtist(id));
    }

    @GetMapping("/{id}/songs")
    public ResponseEntity<List<SongResponse>> getArtistSongs(@PathVariable Long id) {
        return ResponseEntity.ok(songService.getSongsByArtist(id));
    }

    @GetMapping("/search")
    public ResponseEntity<Page<UserProfileResponse>> searchArtists(@RequestParam String name, Pageable pageable) {
        return ResponseEntity.ok(userRepository.searchArtistsByName(name, pageable)
                .map(userMapper::toUserProfileResponse));
    }
}