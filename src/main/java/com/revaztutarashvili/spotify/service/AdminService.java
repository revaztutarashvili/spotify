package com.revaztutarashvili.spotify.service;

import com.revaztutarashvili.spotify.dto.request.AlbumRequest;
import com.revaztutarashvili.spotify.dto.request.SongRequest;
import com.revaztutarashvili.spotify.dto.response.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AdminService {
    // User Management
    Page<UserProfileResponse> getAllUsers(Pageable pageable);
    UserProfileResponse getUserById(Long userId);
    MessageResponse deleteUser(Long userId); // Soft delete
    MessageResponse blockUser(Long userId);
    MessageResponse unblockUser(Long userId);

    // Artist Management
    Page<UserProfileResponse> getAllArtists(Pageable pageable);
    UserProfileResponse getArtistById(Long artistId);
    // Delete, block, unblock for artists will reuse the user methods but are conceptually separate

    // Content Management
    List<AlbumResponse> getArtistAlbums(Long artistId);
    AlbumResponse updateArtistAlbum(Long albumId, AlbumRequest request);
    MessageResponse deleteArtistAlbum(Long albumId);
    List<SongResponse> getArtistSongs(Long artistId);
    SongResponse updateArtistSong(Long songId, SongRequest request);
    MessageResponse deleteArtistSong(Long songId);
}