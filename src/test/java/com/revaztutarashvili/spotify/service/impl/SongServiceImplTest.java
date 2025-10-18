package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.entity.Song;
import com.revaztutarashvili.spotify.entity.SongListenHistory;
import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.enums.Role;
import com.revaztutarashvili.spotify.exception.ResourceNotFoundException;
import com.revaztutarashvili.spotify.mapper.SongMapper;
import com.revaztutarashvili.spotify.repository.SongListenHistoryRepository;
import com.revaztutarashvili.spotify.repository.SongRepository;
import com.revaztutarashvili.spotify.repository.UserRepository;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SongServiceImplTest {

    @Mock
    private SongRepository songRepository;
    @Mock
    private SongListenHistoryRepository listenHistoryRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private SongMapper songMapper;

    @InjectMocks
    private SongServiceImpl songService;

    private User user;
    private UserPrincipal userPrincipal;
    private Song song;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setRole(Role.USER);
        userPrincipal = UserPrincipal.create(user);

        song = new Song();
        song.setId(100L);
    }

    @Test
    @DisplayName("სიმღერის დაკვრა წარმატებით - იქმნება ისტორიის ჩანაწერი")
    void playSong_Success_CreatesHistoryRecord() {
        // Arrange
        when(songRepository.findById(100L)).thenReturn(Optional.of(song));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        // Act
        songService.playSong(100L, userPrincipal);

        // Assert
        verify(listenHistoryRepository, times(1)).save(any(SongListenHistory.class));
        verify(songMapper, times(1)).toSongResponse(song);
    }

    @Test
    @DisplayName("სიმღერის დაკვრა - სიმღერა არ მოიძებნა")
    void playSong_SongNotFound_ThrowsResourceNotFoundException() {
        // Arrange
        when(songRepository.findById(100L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> songService.playSong(100L, userPrincipal));
        verify(listenHistoryRepository, never()).save(any());
    }


}