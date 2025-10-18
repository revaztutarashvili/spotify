package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.dto.request.AlbumRequest;
import com.revaztutarashvili.spotify.entity.Album;
import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.enums.Role;
import com.revaztutarashvili.spotify.exception.ForbiddenException;
import com.revaztutarashvili.spotify.mapper.AlbumMapper;
import com.revaztutarashvili.spotify.mapper.ArtistMapper;
import com.revaztutarashvili.spotify.repository.*;
import com.revaztutarashvili.spotify.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ArtistServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private AlbumRepository albumRepository;
    @Mock
    private SongRepository songRepository;
    @Mock
    private AlbumMapper albumMapper;
    @Mock
    private ArtistMapper artistMapper;
    // Other mocks can be added if needed

    @InjectMocks
    private ArtistServiceImpl artistService;

    private User artist;
    private UserPrincipal artistPrincipal;

    @BeforeEach
    void setUp() {
        artist = new User();
        artist.setId(1L);
        artist.setRole(Role.ARTIST);
        artistPrincipal = UserPrincipal.create(artist);
    }

    @Test
    @DisplayName("ალბომის შექმნა წარმატებით არტისტის მიერ")
    void createAlbum_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(artist));
        when(albumRepository.save(any(Album.class))).thenReturn(new Album());

        // Act
        artistService.createAlbum(new AlbumRequest(), artistPrincipal);

        // Assert
        verify(albumRepository, times(1)).save(any(Album.class));
    }

    @Test
    @DisplayName("ალბომის შექმნა - მომხმარებელი არ არის არტისტი")
    void createAlbum_NotAnArtist_ThrowsForbiddenException() {
        // Arrange
        User user = new User();
        user.setId(2L);
        user.setRole(Role.USER);
        UserPrincipal userPrincipal = UserPrincipal.create(user);
        when(userRepository.findById(2L)).thenReturn(Optional.of(user));

        // Act & Assert
        assertThrows(ForbiddenException.class, () -> artistService.createAlbum(new AlbumRequest(), userPrincipal));
    }

    @Test
    @DisplayName("ალბომის წაშლა, რომელსაც აქვს სიმღერები - ისვრის გამონაკლისს")
    void deleteAlbum_WithSongs_ThrowsForbiddenException() {
        // Arrange
        Album album = new Album();
        album.setArtist(artist);
        when(userRepository.findById(1L)).thenReturn(Optional.of(artist));
        when(albumRepository.findById(10L)).thenReturn(Optional.of(album));
        when(songRepository.findByAlbumId(10L)).thenReturn(Collections.singletonList(new com.revaztutarashvili.spotify.entity.Song()));

        // Act & Assert
        assertThrows(ForbiddenException.class, () -> artistService.deleteAlbum(10L, artistPrincipal));
    }
}