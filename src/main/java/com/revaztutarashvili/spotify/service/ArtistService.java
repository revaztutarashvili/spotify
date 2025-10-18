package com.revaztutarashvili.spotify.service;

import com.revaztutarashvili.spotify.dto.request.AlbumRequest;
import com.revaztutarashvili.spotify.dto.request.SongRequest;
import com.revaztutarashvili.spotify.dto.response.AlbumResponse;
import com.revaztutarashvili.spotify.dto.response.ArtistProfileResponse;
import com.revaztutarashvili.spotify.dto.response.MessageResponse;
import com.revaztutarashvili.spotify.dto.response.SongResponse;
import com.revaztutarashvili.spotify.security.UserPrincipal;

import java.util.List;

public interface ArtistService {
    // Album Management
    AlbumResponse createAlbum(AlbumRequest request, UserPrincipal currentUser);
    List<AlbumResponse> getMyAlbums(UserPrincipal currentUser);
    AlbumResponse updateAlbum(Long albumId, AlbumRequest request, UserPrincipal currentUser);
    MessageResponse deleteAlbum(Long albumId, UserPrincipal currentUser);

    // Song Management
    SongResponse createSong(SongRequest request, UserPrincipal currentUser);
    List<SongResponse> getMySongs(UserPrincipal currentUser);
    SongResponse updateSong(Long songId, SongRequest request, UserPrincipal currentUser);
    MessageResponse deleteSong(Long songId, UserPrincipal currentUser);

    // Public Profile
    ArtistProfileResponse getArtistProfile(Long artistId);
}