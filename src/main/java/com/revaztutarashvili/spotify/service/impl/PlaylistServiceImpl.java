package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.aspect.LogExecutionTime;
import com.revaztutarashvili.spotify.dto.request.PlaylistRequest;
import com.revaztutarashvili.spotify.dto.response.MessageResponse;
import com.revaztutarashvili.spotify.dto.response.PlaylistResponse;
import com.revaztutarashvili.spotify.dto.response.SongResponse;
import com.revaztutarashvili.spotify.entity.Playlist;
import com.revaztutarashvili.spotify.entity.PlaylistSong;
import com.revaztutarashvili.spotify.entity.Song;
import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.enums.Genre;
import com.revaztutarashvili.spotify.exception.ForbiddenException;
import com.revaztutarashvili.spotify.exception.ResourceNotFoundException;
import com.revaztutarashvili.spotify.mapper.PlaylistMapper;
import com.revaztutarashvili.spotify.mapper.SongMapper;
import com.revaztutarashvili.spotify.repository.*;
import com.revaztutarashvili.spotify.security.UserPrincipal;
import com.revaztutarashvili.spotify.service.PlaylistService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PlaylistServiceImpl implements PlaylistService {

    private final PlaylistRepository playlistRepository;
    private final PlaylistSongRepository playlistSongRepository;
    private final SongRepository songRepository;
    private final UserRepository userRepository;
    private final SongListenHistoryRepository listenHistoryRepository;
    private final PlaylistMapper playlistMapper;
    private final SongMapper songMapper;

    public PlaylistServiceImpl(PlaylistRepository playlistRepository, PlaylistSongRepository playlistSongRepository, SongRepository songRepository, UserRepository userRepository, SongListenHistoryRepository listenHistoryRepository, PlaylistMapper playlistMapper, SongMapper songMapper) {
        this.playlistRepository = playlistRepository;
        this.playlistSongRepository = playlistSongRepository;
        this.songRepository = songRepository;
        this.userRepository = userRepository;
        this.listenHistoryRepository = listenHistoryRepository;
        this.playlistMapper = playlistMapper;
        this.songMapper = songMapper;
    }

    @Override
    @Transactional
    public PlaylistResponse createPlaylist(PlaylistRequest request, UserPrincipal currentUser) {
        User user = getUserFromPrincipal(currentUser);
        Playlist playlist = new Playlist();
        playlist.setName(request.getName());
        playlist.setPublic(request.getIsPublic());
        playlist.setUser(user);
        Playlist savedPlaylist = playlistRepository.save(playlist);
        return playlistMapper.toPlaylistResponse(savedPlaylist, false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlaylistResponse> getUserPlaylists(UserPrincipal currentUser) {
        return playlistRepository.findByUserId(currentUser.getId()).stream()
                .map(playlist -> playlistMapper.toPlaylistResponse(playlist, false))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PlaylistResponse getPlaylistById(Long playlistId) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist not found with id: " + playlistId));
        return playlistMapper.toPlaylistResponse(playlist, true);
    }

    @Override
    @Transactional
    public PlaylistResponse updatePlaylist(Long playlistId, PlaylistRequest request, UserPrincipal currentUser) {
        Playlist playlist = getPlaylistAndVerifyOwnership(playlistId, currentUser);
        playlist.setName(request.getName());
        playlist.setPublic(request.getIsPublic());
        Playlist updatedPlaylist = playlistRepository.save(playlist);
        return playlistMapper.toPlaylistResponse(updatedPlaylist, false);
    }

    @Override
    @Transactional
    public MessageResponse deletePlaylist(Long playlistId, UserPrincipal currentUser) {
        Playlist playlist = getPlaylistAndVerifyOwnership(playlistId, currentUser);
        playlistRepository.delete(playlist);
        return new MessageResponse("Playlist deleted successfully.");
    }

    @Override
    @Transactional
    public MessageResponse addSongToPlaylist(Long playlistId, Long songId, UserPrincipal currentUser) {
        Playlist playlist = getPlaylistAndVerifyOwnership(playlistId, currentUser);
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new ResourceNotFoundException("Song not found with id: " + songId));

        if (playlistSongRepository.existsByPlaylistIdAndSongId(playlistId, songId)) {
            throw new IllegalArgumentException("Song already exists in the playlist.");
        }

        PlaylistSong playlistSong = new PlaylistSong();
        playlistSong.setPlaylist(playlist);
        playlistSong.setSong(song);
        playlistSongRepository.save(playlistSong);

        return new MessageResponse("Song added to playlist successfully.");
    }

    @Override
    @Transactional
    public MessageResponse removeSongFromPlaylist(Long playlistId, Long songId, UserPrincipal currentUser) {
        getPlaylistAndVerifyOwnership(playlistId, currentUser);
        if (!playlistSongRepository.existsByPlaylistIdAndSongId(playlistId, songId)) {
            throw new ResourceNotFoundException("Song not found in playlist.");
        }
        playlistSongRepository.deleteByPlaylistIdAndSongId(playlistId, songId);
        return new MessageResponse("Song removed from playlist successfully.");
    }

    @Override
    @LogExecutionTime
    @Transactional(readOnly = true)
    public List<PlaylistResponse> getSuggestedPlaylists(UserPrincipal currentUser) {
        List<Genre> topGenres = getTopListenedGenres(currentUser.getId());
        if (topGenres.isEmpty()) {
            User user = getUserFromPrincipal(currentUser);
            topGenres = user.getFavoriteGenres();
        }
        if (topGenres.isEmpty()) {
            return Collections.emptyList();
        }

        List<PlaylistResponse> suggestedPlaylists = new ArrayList<>();
        for (Genre genre : topGenres) {
            PlaylistResponse mix = new PlaylistResponse();
            mix.setName("Your " + genre.name().charAt(0) + genre.name().substring(1).toLowerCase() + " Mix");
            mix.setPublic(false);

            Pageable pageable = PageRequest.of(0, 20);
            List<SongResponse> topSongs = songRepository.findTopSongsByGenre(genre, pageable).stream()
                    .map(songMapper::toSongResponse)
                    .collect(Collectors.toList());
            mix.setSongs(topSongs);
            mix.setSongsCount(topSongs.size());
            suggestedPlaylists.add(mix);
        }
        return suggestedPlaylists;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PlaylistResponse> getSimilarPlaylists(UserPrincipal currentUser, int page, int size) {
        User user = getUserFromPrincipal(currentUser);
        List<Genre> favoriteGenres = user.getFavoriteGenres();

        if (favoriteGenres == null || favoriteGenres.isEmpty()) {
            favoriteGenres = getTopListenedGenres(currentUser.getId());
        }

        if (favoriteGenres.isEmpty()) {
            return Collections.emptyList();
        }

        Pageable pageable = PageRequest.of(page, size);
        List<Playlist> similarPlaylists = playlistRepository.findPublicPlaylistsByGenres(
                favoriteGenres,
                currentUser.getId(),
                pageable
        );

        return similarPlaylists.stream()
                .map(playlist -> playlistMapper.toPlaylistResponse(playlist, false))
                .collect(Collectors.toList());
    }

    private User getUserFromPrincipal(UserPrincipal principal) {
        return userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + principal.getId()));
    }

    private Playlist getPlaylistAndVerifyOwnership(Long playlistId, UserPrincipal currentUser) {
        Playlist playlist = playlistRepository.findById(playlistId)
                .orElseThrow(() -> new ResourceNotFoundException("Playlist not found with id: " + playlistId));
        if (!playlist.getUser().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("You do not have permission to modify this playlist.");
        }
        return playlist;
    }

    private List<Genre> getTopListenedGenres(Long userId) {
        List<Object[]> results = listenHistoryRepository.findTopGenresByUserId(userId);
        return results.stream()
                .limit(3)
                .map(result -> (Genre) result[0])
                .collect(Collectors.toList());
    }
}