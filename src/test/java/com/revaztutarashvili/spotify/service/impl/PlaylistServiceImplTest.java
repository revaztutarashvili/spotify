package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.dto.request.PlaylistRequest;
import com.revaztutarashvili.spotify.entity.Playlist;
import com.revaztutarashvili.spotify.entity.Song;
import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.exception.ForbiddenException;
import com.revaztutarashvili.spotify.exception.ResourceNotFoundException;
import com.revaztutarashvili.spotify.mapper.PlaylistMapper;
import com.revaztutarashvili.spotify.repository.*;
import com.revaztutarashvili.spotify.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PlaylistServiceImplTest {

    @Mock
    private PlaylistRepository playlistRepository;
    @Mock
    private PlaylistSongRepository playlistSongRepository;
    @Mock
    private SongRepository songRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private PlaylistMapper playlistMapper;

    @InjectMocks
    private PlaylistServiceImpl playlistService;

    private User user;
    private UserPrincipal userPrincipal;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setRole(com.revaztutarashvili.spotify.enums.Role.USER);
        userPrincipal = UserPrincipal.create(user);
    }

    @Test
    @DisplayName("ფლეილისტის შექმნა წარმატებით")
    void createPlaylist_Success() {
        // Arrange
        PlaylistRequest request = new PlaylistRequest();
        request.setName("My Rock Playlist");
        request.setIsPublic(true);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(playlistRepository.save(any(Playlist.class))).thenReturn(new Playlist());

        // Act
        playlistService.createPlaylist(request, userPrincipal);

        // Assert
        verify(playlistRepository, times(1)).save(any(Playlist.class));
        verify(playlistMapper, times(1)).toPlaylistResponse(any(Playlist.class), eq(false));
    }

    @Test
    @DisplayName("სიმღერის დამატება ფლეილისტში წარმატებით")
    void addSongToPlaylist_Success() {
        // Arrange
        Playlist playlist = new Playlist();
        playlist.setUser(user);
        Song song = new Song();

        when(playlistRepository.findById(10L)).thenReturn(Optional.of(playlist));
        when(songRepository.findById(100L)).thenReturn(Optional.of(song));
        when(playlistSongRepository.existsByPlaylistIdAndSongId(10L, 100L)).thenReturn(false);

        // Act
        playlistService.addSongToPlaylist(10L, 100L, userPrincipal);

        // Assert
        verify(playlistSongRepository, times(1)).save(any());
    }

    @Test
    @DisplayName("სიმღერის დამატება ფლეილისტში - მომხმარებელი არ არის მფლობელი")
    void addSongToPlaylist_NotOwner_ThrowsForbiddenException() {
        // Arrange
        User anotherUser = new User();
        anotherUser.setId(2L);
        Playlist playlist = new Playlist();
        playlist.setUser(anotherUser);

        when(playlistRepository.findById(10L)).thenReturn(Optional.of(playlist));

        // Act & Assert
        assertThrows(ForbiddenException.class, () -> playlistService.addSongToPlaylist(10L, 100L, userPrincipal));
    }
}