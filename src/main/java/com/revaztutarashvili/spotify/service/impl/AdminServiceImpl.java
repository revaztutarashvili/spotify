package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.dto.request.AlbumRequest;
import com.revaztutarashvili.spotify.dto.request.SongRequest;
import com.revaztutarashvili.spotify.dto.response.*;
import com.revaztutarashvili.spotify.entity.Album;
import com.revaztutarashvili.spotify.entity.Song;
import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.enums.Role;
import com.revaztutarashvili.spotify.enums.UserStatus;
import com.revaztutarashvili.spotify.exception.ForbiddenException;
import com.revaztutarashvili.spotify.exception.ResourceNotFoundException;
import com.revaztutarashvili.spotify.mapper.AlbumMapper;
import com.revaztutarashvili.spotify.mapper.SongMapper;
import com.revaztutarashvili.spotify.mapper.UserMapper;
import com.revaztutarashvili.spotify.repository.AlbumRepository;
import com.revaztutarashvili.spotify.repository.SongRepository;
import com.revaztutarashvili.spotify.repository.UserRepository;
import com.revaztutarashvili.spotify.service.AdminService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final AlbumRepository albumRepository;
    private final SongRepository songRepository;
    private final UserMapper userMapper;
    private final AlbumMapper albumMapper;
    private final SongMapper songMapper;

    public AdminServiceImpl(UserRepository userRepository, AlbumRepository albumRepository, SongRepository songRepository, UserMapper userMapper, AlbumMapper albumMapper, SongMapper songMapper) {
        this.userRepository = userRepository;
        this.albumRepository = albumRepository;
        this.songRepository = songRepository;
        this.userMapper = userMapper;
        this.albumMapper = albumMapper;
        this.songMapper = songMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserProfileResponse> getAllUsers(Pageable pageable) {
        return userRepository.findByRoleAndDeleted(Role.USER, false, pageable)
                .map(userMapper::toUserProfileResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getUserById(Long userId) {
        return userMapper.toUserProfileResponse(findUserByIdAndValidateRole(userId, Role.USER));
    }

    @Override
    @Transactional
    public MessageResponse deleteUser(Long userId) {
        User user = findUserById(userId);
        user.setDeleted(true);
        user.setStatus(UserStatus.DELETED);
        userRepository.save(user);
        return new MessageResponse("User with id " + userId + " has been soft-deleted.");
    }

    @Override
    @Transactional
    public MessageResponse blockUser(Long userId) {
        User user = findUserById(userId);
        if (user.getStatus() == UserStatus.BLOCKED) {
            return new MessageResponse("User is already blocked.");
        }
        user.setStatus(UserStatus.BLOCKED);
        userRepository.save(user);
        return new MessageResponse("User with id " + userId + " has been blocked.");
    }

    @Override
    @Transactional
    public MessageResponse unblockUser(Long userId) {
        User user = findUserById(userId);
        if (user.getStatus() == UserStatus.ACTIVE) {
            return new MessageResponse("User is already active.");
        }
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
        return new MessageResponse("User with id " + userId + " has been unblocked.");
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UserProfileResponse> getAllArtists(Pageable pageable) {
        return userRepository.findByRoleAndDeleted(Role.ARTIST, false, pageable)
                .map(userMapper::toUserProfileResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getArtistById(Long artistId) {
        return userMapper.toUserProfileResponse(findUserByIdAndValidateRole(artistId, Role.ARTIST));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlbumResponse> getArtistAlbums(Long artistId) {
        findUserByIdAndValidateRole(artistId, Role.ARTIST); // Validate that the ID belongs to an artist
        return albumRepository.findByArtistId(artistId).stream()
                .map(album -> albumMapper.toAlbumResponse(album, false))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AlbumResponse updateArtistAlbum(Long albumId, AlbumRequest request) {
        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new ResourceNotFoundException("Album not found with id: " + albumId));
        album.setName(request.getName());
        album.setReleaseDate(request.getReleaseDate());
        album.setCoverImage(request.getCoverImage());
        return albumMapper.toAlbumResponse(albumRepository.save(album), false);
    }

    @Override
    @Transactional
    public MessageResponse deleteArtistAlbum(Long albumId) {
        Album album = albumRepository.findById(albumId)
                .orElseThrow(() -> new ResourceNotFoundException("Album not found with id: " + albumId));
        if (!songRepository.findByAlbumId(albumId).isEmpty()) {
            throw new ForbiddenException("Cannot delete album with existing songs. Please delete songs first.");
        }
        albumRepository.delete(album);
        return new MessageResponse("Album deleted successfully by admin.");
    }

    @Override
    @Transactional(readOnly = true)
    public List<SongResponse> getArtistSongs(Long artistId) {
        findUserByIdAndValidateRole(artistId, Role.ARTIST); // Validate that the ID belongs to an artist
        return songRepository.findByArtistId(artistId).stream()
                .map(songMapper::toSongResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SongResponse updateArtistSong(Long songId, SongRequest request) {
        Song song = songRepository.findById(songId)
                .orElseThrow(() -> new ResourceNotFoundException("Song not found with id: " + songId));
        Album album = albumRepository.findById(request.getAlbumId())
                .orElseThrow(() -> new ResourceNotFoundException("Album not found with id: " + request.getAlbumId()));

        song.setName(request.getName());
        song.setGenre(request.getGenre());
        song.setDuration(request.getDuration());
        song.setReleaseDate(request.getReleaseDate());
        song.setAlbum(album);
        return songMapper.toSongResponse(songRepository.save(song));
    }

    @Override
    @Transactional
    public MessageResponse deleteArtistSong(Long songId) {
        if (!songRepository.existsById(songId)) {
            throw new ResourceNotFoundException("Song not found with id: " + songId);
        }
        songRepository.deleteById(songId);
        return new MessageResponse("Song deleted successfully by admin.");
    }

    // Helper Methods
    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    private User findUserByIdAndValidateRole(Long userId, Role role) {
        User user = findUserById(userId);
        if (user.getRole() != role) {
            throw new ResourceNotFoundException("User with id " + userId + " is not a " + role);
        }
        return user;
    }
}