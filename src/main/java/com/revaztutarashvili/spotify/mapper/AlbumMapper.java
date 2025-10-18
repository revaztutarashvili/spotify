package com.revaztutarashvili.spotify.mapper;

import com.revaztutarashvili.spotify.dto.response.AlbumResponse;
import com.revaztutarashvili.spotify.entity.Album;
import com.revaztutarashvili.spotify.repository.SongRepository;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.stream.Collectors;

@Component
public class AlbumMapper {

    private final SongRepository songRepository;
    private final SongMapper songMapper;

    public AlbumMapper(SongRepository songRepository, SongMapper songMapper) {
        this.songRepository = songRepository;
        this.songMapper = songMapper;
    }

    public AlbumResponse toAlbumResponse(Album album, boolean includeSongs) {
        if (album == null) {
            return null;
        }

        AlbumResponse response = new AlbumResponse();
        response.setId(album.getId());
        response.setName(album.getName());
        response.setReleaseDate(album.getReleaseDate());
        response.setCoverImage(album.getCoverImage());

        if (album.getArtist() != null) {
            response.setArtistId(album.getArtist().getId());
            response.setArtistName(album.getArtist().getUsername());
        }

        var songs = songRepository.findByAlbumId(album.getId());
        response.setSongsCount(songs.size());

        if (includeSongs) {
            response.setSongs(songs.stream()
                    .map(songMapper::toSongResponse)
                    .collect(Collectors.toList()));
        } else {
            response.setSongs(Collections.emptyList());
        }

        return response;
    }
}