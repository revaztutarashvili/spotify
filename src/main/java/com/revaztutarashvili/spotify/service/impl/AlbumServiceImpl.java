package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.dto.response.AlbumResponse;
import com.revaztutarashvili.spotify.exception.ResourceNotFoundException;
import com.revaztutarashvili.spotify.mapper.AlbumMapper;
import com.revaztutarashvili.spotify.repository.AlbumRepository;
import com.revaztutarashvili.spotify.service.AlbumService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AlbumServiceImpl implements AlbumService {

    private final AlbumRepository albumRepository;
    private final AlbumMapper albumMapper;

    public AlbumServiceImpl(AlbumRepository albumRepository, AlbumMapper albumMapper) {
        this.albumRepository = albumRepository;
        this.albumMapper = albumMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public AlbumResponse getAlbumById(Long albumId) {
        return albumRepository.findById(albumId)
                .map(album -> albumMapper.toAlbumResponse(album, true))
                .orElseThrow(() -> new ResourceNotFoundException("Album not found with id: " + albumId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlbumResponse> getAlbumsByArtist(Long artistId) {
        return albumRepository.findByArtistId(artistId).stream()
                .map(album -> albumMapper.toAlbumResponse(album, false))
                .collect(Collectors.toList());
    }
}