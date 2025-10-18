package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.aspect.LogExecutionTime;
import com.revaztutarashvili.spotify.dto.request.AlbumRequest;
import com.revaztutarashvili.spotify.dto.request.SongRequest;
import com.revaztutarashvili.spotify.dto.response.*;
import com.revaztutarashvili.spotify.entity.Album;
import com.revaztutarashvili.spotify.entity.Song;
import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.enums.Genre;
import com.revaztutarashvili.spotify.enums.Role;
import com.revaztutarashvili.spotify.exception.ForbiddenException;
import com.revaztutarashvili.spotify.exception.ResourceNotFoundException;
import com.revaztutarashvili.spotify.mapper.AlbumMapper;
import com.revaztutarashvili.spotify.mapper.ArtistMapper;
import com.revaztutarashvili.spotify.mapper.SongMapper;
import com.revaztutarashvili.spotify.repository.*;
import com.revaztutarashvili.spotify.security.UserPrincipal;
import com.revaztutarashvili.spotify.service.ArtistService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ArtistServiceImpl implements ArtistService {

    private final UserRepository userRepository;
    private final AlbumRepository albumRepository;
    private final SongRepository songRepository;
    private final SongListenHistoryRepository listenHistoryRepository;
    private final MonthlyListenersReportRepository monthlyListenersRepository;
    private final AlbumMapper albumMapper;
    private final SongMapper songMapper;
    private final ArtistMapper artistMapper;

    public ArtistServiceImpl(UserRepository userRepository, AlbumRepository albumRepository, SongRepository songRepository, SongListenHistoryRepository listenHistoryRepository, MonthlyListenersReportRepository monthlyListenersRepository, AlbumMapper albumMapper, SongMapper songMapper, ArtistMapper artistMapper) {
        this.userRepository = userRepository;
        this.albumRepository = albumRepository;
        this.songRepository = songRepository;
        this.listenHistoryRepository = listenHistoryRepository;
        this.monthlyListenersRepository = monthlyListenersRepository;
        this.albumMapper = albumMapper;
        this.songMapper = songMapper;
        this.artistMapper = artistMapper;
    }

    // Album Management
    @Override
    @Transactional
    public AlbumResponse createAlbum(AlbumRequest request, UserPrincipal currentUser) {
        User artist = getArtistFromPrincipal(currentUser);
        Album album = new Album();
        album.setName(request.getName());
        album.setReleaseDate(request.getReleaseDate());
        album.setCoverImage(request.getCoverImage());
        album.setArtist(artist);
        return albumMapper.toAlbumResponse(albumRepository.save(album), false);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlbumResponse> getMyAlbums(UserPrincipal currentUser) {
        User artist = getArtistFromPrincipal(currentUser);
        return albumRepository.findByArtistId(artist.getId()).stream()
                .map(album -> albumMapper.toAlbumResponse(album, false))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AlbumResponse updateAlbum(Long albumId, AlbumRequest request, UserPrincipal currentUser) {
        User artist = getArtistFromPrincipal(currentUser);
        Album album = getAlbumAndVerifyOwnership(albumId, artist.getId());
        album.setName(request.getName());
        album.setReleaseDate(request.getReleaseDate());
        album.setCoverImage(request.getCoverImage());
        return albumMapper.toAlbumResponse(albumRepository.save(album), false);
    }

    @Override
    @Transactional
    public MessageResponse deleteAlbum(Long albumId, UserPrincipal currentUser) {
        User artist = getArtistFromPrincipal(currentUser);
        Album album = getAlbumAndVerifyOwnership(albumId, artist.getId());
        if (!songRepository.findByAlbumId(albumId).isEmpty()) {
            throw new ForbiddenException("Cannot delete album with existing songs.");
        }
        albumRepository.delete(album);
        return new MessageResponse("Album deleted successfully.");
    }

    // Song Management
    @Override
    @Transactional
    public SongResponse createSong(SongRequest request, UserPrincipal currentUser) {
        User artist = getArtistFromPrincipal(currentUser);
        Album album = getAlbumAndVerifyOwnership(request.getAlbumId(), artist.getId());

        Song song = new Song();
        song.setName(request.getName());
        song.setGenre(request.getGenre());
        song.setDuration(request.getDuration());
        song.setReleaseDate(request.getReleaseDate());
        song.setAlbum(album);
        song.setArtist(artist);
        return songMapper.toSongResponse(songRepository.save(song));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SongResponse> getMySongs(UserPrincipal currentUser) {
        User artist = getArtistFromPrincipal(currentUser);
        return songRepository.findByArtistId(artist.getId()).stream()
                .map(songMapper::toSongResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SongResponse updateSong(Long songId, SongRequest request, UserPrincipal currentUser) {
        User artist = getArtistFromPrincipal(currentUser);
        Song song = getSongAndVerifyOwnership(songId, artist.getId());
        Album album = getAlbumAndVerifyOwnership(request.getAlbumId(), artist.getId());

        song.setName(request.getName());
        song.setGenre(request.getGenre());
        song.setDuration(request.getDuration());
        song.setReleaseDate(request.getReleaseDate());
        song.setAlbum(album);
        return songMapper.toSongResponse(songRepository.save(song));
    }

    @Override
    @Transactional
    public MessageResponse deleteSong(Long songId, UserPrincipal currentUser) {
        User artist = getArtistFromPrincipal(currentUser);
        Song song = getSongAndVerifyOwnership(songId, artist.getId());
        songRepository.delete(song);
        return new MessageResponse("Song deleted successfully.");
    }

    // Public Profile
    @Override
    @Transactional(readOnly = true)
    @LogExecutionTime
    public ArtistProfileResponse getArtistProfile(Long artistId) {
        User artist = userRepository.findById(artistId)
                .filter(user -> user.getRole() == Role.ARTIST)
                .orElseThrow(() -> new ResourceNotFoundException("Artist not found with id: " + artistId));

        int albumsCount = albumRepository.findByArtistId(artistId).size();
        int songsCount = songRepository.findByArtistId(artistId).size();

        long monthlyListeners = monthlyListenersRepository.findTopByArtistIdOrderByReportDateDesc(artistId)
                .map(report -> report.getMonthlyListeners())
                .orElse(0L);

        List<SongResponse> topSongs = listenHistoryRepository.findTopListenedSongsByArtist(artistId, PageRequest.of(0, 10))
                .stream().map(songMapper::toSongResponse).collect(Collectors.toList());

        List<Genre> topGenres = songRepository.findTopGenresByArtist(artistId, PageRequest.of(0, 3));

        List<ArtistSuggestionResponse> similarArtists = getSimilarArtists(artistId);

        return artistMapper.toArtistProfileResponse(artist, albumsCount, songsCount, monthlyListeners, topGenres, topSongs, similarArtists);
    }

    private List<ArtistSuggestionResponse> getSimilarArtists(Long artistId) {
        List<Genre> topGenres = songRepository.findTopGenresByArtist(artistId, PageRequest.of(0, 3));
        if (topGenres.isEmpty()) {
            return Collections.emptyList();
        }
        return userRepository.findSimilarArtistsByGenres(artistId, topGenres, PageRequest.of(0, 5))
                .stream()
                .map(artistMapper::toArtistSuggestionResponse)
                .collect(Collectors.toList());
    }

    // Helper Methods
    private User getArtistFromPrincipal(UserPrincipal principal) {
        User user = userRepository.findById(principal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() != Role.ARTIST) {
            throw new ForbiddenException("User is not an artist.");
        }
        return user;
    }

    private Album getAlbumAndVerifyOwnership(Long albumId, Long artistId) {
        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new ResourceNotFoundException("Album not found with id: " + albumId));
        if (!album.getArtist().getId().equals(artistId)) {
            throw new ForbiddenException("You do not own this album.");
        }
        return album;
    }

    private Song getSongAndVerifyOwnership(Long songId, Long artistId) {
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new ResourceNotFoundException("Song not found with id: " + songId));
        if (!song.getArtist().getId().equals(artistId)) {
            throw new ForbiddenException("You do not own this song.");
        }
        return song;
    }
}