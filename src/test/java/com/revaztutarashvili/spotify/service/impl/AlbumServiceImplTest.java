package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.dto.response.AlbumResponse;
import com.revaztutarashvili.spotify.entity.Album;
import com.revaztutarashvili.spotify.exception.ResourceNotFoundException;
import com.revaztutarashvili.spotify.mapper.AlbumMapper;
import com.revaztutarashvili.spotify.repository.AlbumRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlbumServiceImplTest {

    @Mock
    private AlbumRepository albumRepository;

    @Mock
    private AlbumMapper albumMapper;

    @InjectMocks
    private AlbumServiceImpl albumService;

    @Test
    @DisplayName("ალბომის ID-ით წამოღება წარმატებით")
    void getAlbumById_Success() {
        // Arrange
        Album album = new Album();
        album.setId(1L);
        AlbumResponse albumResponse = new AlbumResponse();
        albumResponse.setId(1L);

        when(albumRepository.findById(1L)).thenReturn(Optional.of(album));
        when(albumMapper.toAlbumResponse(album, true)).thenReturn(albumResponse);

        // Act
        AlbumResponse result = albumService.getAlbumById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(albumRepository, times(1)).findById(1L);
        verify(albumMapper, times(1)).toAlbumResponse(album, true);
    }

    @Test
    @DisplayName("ალბომის ID-ით წამოღება - ალბომი არ მოიძებნა")
    void getAlbumById_NotFound_ThrowsResourceNotFoundException() {
        // Arrange
        when(albumRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> albumService.getAlbumById(1L));
    }

    @Test
    @DisplayName("არტისტის ალბომების წამოღება წარმატებით")
    void getAlbumsByArtist_Success() {
        // Arrange
        Album album = new Album();
        List<Album> albums = Collections.singletonList(album);
        when(albumRepository.findByArtistId(10L)).thenReturn(albums);

        // Act
        albumService.getAlbumsByArtist(10L);

        // Assert
        verify(albumRepository, times(1)).findByArtistId(10L);
        verify(albumMapper, times(1)).toAlbumResponse(album, false);
    }
}