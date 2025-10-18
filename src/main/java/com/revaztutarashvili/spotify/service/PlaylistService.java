package com.revaztutarashvili.spotify.service;

import com.revaztutarashvili.spotify.dto.request.PlaylistRequest;
import com.revaztutarashvili.spotify.dto.response.MessageResponse;
import com.revaztutarashvili.spotify.dto.response.PlaylistResponse;
import com.revaztutarashvili.spotify.security.UserPrincipal;

import java.util.List;

public interface PlaylistService {
    PlaylistResponse createPlaylist(PlaylistRequest request, UserPrincipal currentUser);
    List<PlaylistResponse> getUserPlaylists(UserPrincipal currentUser);
    PlaylistResponse getPlaylistById(Long playlistId);
    PlaylistResponse updatePlaylist(Long playlistId, PlaylistRequest request, UserPrincipal currentUser);
    MessageResponse deletePlaylist(Long playlistId, UserPrincipal currentUser);
    MessageResponse addSongToPlaylist(Long playlistId, Long songId, UserPrincipal currentUser);
    MessageResponse removeSongFromPlaylist(Long playlistId, Long songId, UserPrincipal currentUser);
    List<PlaylistResponse> getSuggestedPlaylists(UserPrincipal currentUser);
    List<PlaylistResponse> getSimilarPlaylists(UserPrincipal currentUser, int page, int size);
}