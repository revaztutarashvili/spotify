package com.revaztutarashvili.spotify.mapper;

import com.revaztutarashvili.spotify.dto.response.PlaylistResponse;
import com.revaztutarashvili.spotify.entity.Playlist;
import com.revaztutarashvili.spotify.entity.PlaylistSong;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.stream.Collectors;

@Component
public class PlaylistMapper {

    private final SongMapper songMapper;

    public PlaylistMapper(SongMapper songMapper) {
        this.songMapper = songMapper;
    }

    public PlaylistResponse toPlaylistResponse(Playlist playlist, boolean includeSongs) {
        if (playlist == null) {
            return null;
        }

        PlaylistResponse response = new PlaylistResponse();
        response.setId(playlist.getId());
        response.setName(playlist.getName());
        response.setPublic(playlist.isPublic());
        response.setCreatedAt(playlist.getCreatedAt());

        if (playlist.getUser() != null) {
            response.setUserId(playlist.getUser().getId());
            response.setUsername(playlist.getUser().getUsername());
        }

        int songCount = (playlist.getPlaylistSongs() != null) ? playlist.getPlaylistSongs().size() : 0;
        response.setSongsCount(songCount);

        if (includeSongs && playlist.getPlaylistSongs() != null) {
            response.setSongs(playlist.getPlaylistSongs().stream()
                    .map(PlaylistSong::getSong)
                    .map(songMapper::toSongResponse)
                    .collect(Collectors.toList()));
        } else {
            response.setSongs(Collections.emptyList());
        }

        return response;
    }
}