package com.revaztutarashvili.spotify.service;

import com.revaztutarashvili.spotify.dto.response.AlbumResponse;

import java.util.List;

public interface AlbumService {
    /**
     * Retrieves a single album by its ID, including all its songs.
     * @param albumId The ID of the album to retrieve.
     * @return An AlbumResponse DTO containing the album details and its songs.
     */
    AlbumResponse getAlbumById(Long albumId);

    /**
     * Retrieves all albums by a specific artist. The response will not include the songs for each album.
     * @param artistId The ID of the artist whose albums are to be retrieved.
     * @return A list of AlbumResponse DTOs.
     */
    List<AlbumResponse> getAlbumsByArtist(Long artistId);
}