package com.revaztutarashvili.spotify.mapper;

import com.revaztutarashvili.spotify.dto.response.SongResponse;
import com.revaztutarashvili.spotify.entity.Song;
import com.revaztutarashvili.spotify.repository.SongListenHistoryRepository;
import org.springframework.stereotype.Component;

@Component
public class SongMapper {

    private final SongListenHistoryRepository listenHistoryRepository;

    public SongMapper(SongListenHistoryRepository listenHistoryRepository) {
        this.listenHistoryRepository = listenHistoryRepository;
    }

    public SongResponse toSongResponse(Song song) {
        if (song == null) {
            return null;
        }

        SongResponse response = new SongResponse();
        response.setId(song.getId());
        response.setName(song.getName());
        response.setGenre(song.getGenre());
        response.setReleaseDate(song.getReleaseDate());
        response.setDuration(song.getDuration());

        if (song.getAlbum() != null) {
            response.setAlbumId(song.getAlbum().getId());
            response.setAlbumName(song.getAlbum().getName());
        }

        if (song.getArtist() != null) {
            response.setArtistId(song.getArtist().getId());
            response.setArtistName(song.getArtist().getUsername());
        }

        // Fetch listen count
        long listenCount = listenHistoryRepository.countBySongId(song.getId());
        response.setListenCount(listenCount);

        return response;
    }
}