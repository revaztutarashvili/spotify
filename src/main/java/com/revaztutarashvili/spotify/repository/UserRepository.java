package com.revaztutarashvili.spotify.repository;

import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.enums.Genre;
import com.revaztutarashvili.spotify.enums.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    Page<User> findByRoleAndDeleted(Role role, boolean deleted, Pageable pageable);

    @Query("SELECT u FROM User u WHERE u.role = 'ARTIST' AND u.username ILIKE %:name%")
    Page<User> searchArtistsByName(@Param("name") String name, Pageable pageable);

    @Query("SELECT DISTINCT u FROM User u JOIN u.favoriteGenres g WHERE u.role = 'ARTIST' AND u.id != :artistId AND g IN :genres")
    List<User> findSimilarArtistsByGenres(@Param("artistId") Long artistId, @Param("genres") List<Genre> genres, Pageable pageable);
}