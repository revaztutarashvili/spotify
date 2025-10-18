package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.dto.response.SongResponse;
import com.revaztutarashvili.spotify.entity.Song;
import com.revaztutarashvili.spotify.entity.SongListenHistory;
import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.exception.ResourceNotFoundException;
import com.revaztutarashvili.spotify.mapper.SongMapper;
import com.revaztutarashvili.spotify.repository.SongListenHistoryRepository;
import com.revaztutarashvili.spotify.repository.SongRepository;
import com.revaztutarashvili.spotify.repository.UserRepository;
import com.revaztutarashvili.spotify.security.UserPrincipal;
import com.revaztutarashvili.spotify.service.SongService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class SongServiceImpl implements SongService {

    private final SongRepository songRepository;
    private final SongListenHistoryRepository listenHistoryRepository;
    private final UserRepository userRepository;
    private final SongMapper songMapper;

    public SongServiceImpl(SongRepository songRepository, SongListenHistoryRepository listenHistoryRepository, UserRepository userRepository, SongMapper songMapper) {
        this.songRepository = songRepository;
        this.listenHistoryRepository = listenHistoryRepository;
        this.userRepository = userRepository;
        this.songMapper = songMapper;
    }

    @Override
    @Transactional
    // @LogExecutionTime // Will be enabled in AOP phase
    public SongResponse playSong(Long songId, UserPrincipal currentUser) {
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new ResourceNotFoundException("Song not found with id: " + songId));
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + currentUser.getId()));

        SongListenHistory history = new SongListenHistory();
        history.setSong(song);
        history.setUser(user);
        history.setListenedAt(LocalDateTime.now());
        listenHistoryRepository.save(history);

        return songMapper.toSongResponse(song);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SongResponse> searchSongs(String name, String artist) {
        boolean hasName = StringUtils.hasText(name);
        boolean hasArtist = StringUtils.hasText(artist);
        List<Song> songs;

        if (hasName && hasArtist) {
            songs = songRepository.searchByNameAndArtist(name, artist);
        } else if (hasName) {
            songs = songRepository.searchByName(name);
        } else if (hasArtist) {
            songs = songRepository.searchByArtist(artist);
        } else {
            songs = Collections.emptyList();
        }

        return songs.stream()
                .map(songMapper::toSongResponse)
                .collect(Collectors.toList());
    }



    @Override
    @Transactional(readOnly = true)
    public SongResponse getSongById(Long songId) {
        return songRepository.findById(songId)
                .map(songMapper::toSongResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Song not found with id: " + songId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SongResponse> getSongsByAlbum(Long albumId) {
        return songRepository.findByAlbumId(albumId).stream()
                .map(songMapper::toSongResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SongResponse> getSongsByArtist(Long artistId) {
        return songRepository.findByArtistId(artistId).stream()
                .map(songMapper::toSongResponse)
                .collect(Collectors.toList());
    }
}