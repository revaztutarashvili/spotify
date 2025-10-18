package com.revaztutarashvili.spotify.repository;

import com.revaztutarashvili.spotify.entity.PlaylistSong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Repository
public interface PlaylistSongRepository extends JpaRepository<PlaylistSong, Long> {

    List<PlaylistSong> findByPlaylistId(Long playlistId);

    boolean existsByPlaylistIdAndSongId(Long playlistId, Long songId);

    @Transactional
    @Modifying
    void deleteByPlaylistIdAndSongId(Long playlistId, Long songId);

    @Transactional
    @Modifying
    void deleteByPlaylistId(Long playlistId);
}