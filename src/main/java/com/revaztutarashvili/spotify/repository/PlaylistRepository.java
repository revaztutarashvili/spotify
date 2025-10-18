package com.revaztutarashvili.spotify.repository;

import com.revaztutarashvili.spotify.entity.Playlist;
import com.revaztutarashvili.spotify.enums.Genre;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlaylistRepository extends JpaRepository<Playlist, Long> {

    List<Playlist> findByUserId(Long userId);

    @Query("SELECT DISTINCT p FROM Playlist p " +
            "JOIN p.playlistSongs ps " +
            "JOIN ps.song s " +
            "WHERE p.isPublic = true " +
            "AND p.user.id != :excludeUserId " +
            "AND s.genre IN :genres " +
            "GROUP BY p.id " +
            "ORDER BY COUNT(s.id) DESC")
    List<Playlist> findPublicPlaylistsByGenres(
            @Param("genres") List<Genre> genres,
            @Param("excludeUserId") Long excludeUserId,
            Pageable pageable
    );
}