package com.revaztutarashvili.spotify.repository;

import com.revaztutarashvili.spotify.entity.Song;
import com.revaztutarashvili.spotify.enums.Genre;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SongRepository extends JpaRepository<Song, Long> {

    List<Song> findByAlbumId(Long albumId);

    List<Song> findByArtistId(Long artistId);

    @Query("SELECT s FROM Song s WHERE s.name ILIKE %:name%")
    List<Song> searchByName(@Param("name") String name);

    @Query("SELECT s FROM Song s JOIN s.artist a WHERE a.username ILIKE %:artistName%")
    List<Song> searchByArtist(@Param("artistName") String artistName);

    List<Song> findTopSongsByGenre(Genre genre, Pageable pageable);

    @Query("SELECT s FROM Song s JOIN s.artist a WHERE s.name ILIKE %:name% AND a.username ILIKE %:artistName%")
    List<Song> searchByNameAndArtist(@Param("name") String name, @Param("artistName") String artistName);

    @Query("SELECT s.genre FROM Song s WHERE s.artist.id = :artistId GROUP BY s.genre ORDER BY COUNT(s.genre) DESC")
    List<Genre> findTopGenresByArtist(@Param("artistId") Long artistId, Pageable pageable);
}