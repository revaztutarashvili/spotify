package com.revaztutarashvili.spotify.service;

import com.revaztutarashvili.spotify.dto.response.SongResponse;
import com.revaztutarashvili.spotify.security.UserPrincipal;

import java.util.List;

public interface SongService {
    SongResponse playSong(Long songId, UserPrincipal currentUser);
    List<SongResponse> searchSongs(String name, String artist);
    SongResponse getSongById(Long songId);
    List<SongResponse> getSongsByAlbum(Long albumId);
    List<SongResponse> getSongsByArtist(Long artistId);
}