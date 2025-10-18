package com.revaztutarashvili.spotify.repository;

import com.revaztutarashvili.spotify.entity.Song;
import com.revaztutarashvili.spotify.entity.SongListenHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SongListenHistoryRepository extends JpaRepository<SongListenHistory, Long> {

    long countBySongId(Long songId);

    // This query finds top listened songs for a specific artist
    @Query("SELECT slh.song FROM SongListenHistory slh WHERE slh.song.artist.id = :artistId GROUP BY slh.song.id ORDER BY COUNT(slh.song.id) DESC")
    List<Song> findTopListenedSongsByArtist(@Param("artistId") Long artistId, Pageable pageable);
    // This query counts unique listeners for an artist in a given time period
    @Query("SELECT COUNT(DISTINCT slh.user.id) FROM SongListenHistory slh WHERE slh.song.artist.id = :artistId AND slh.listenedAt >= :since")
    long countUniqueListenersForArtist(@Param("artistId") Long artistId, @Param("since") LocalDateTime since);

    @Query("SELECT s.genre, COUNT(s.genre) as genre_count FROM SongListenHistory slh JOIN slh.song s WHERE slh.user.id = :userId GROUP BY s.genre ORDER BY genre_count DESC")
    List<Object[]> findTopGenresByUserId(@Param("userId") Long userId);


}