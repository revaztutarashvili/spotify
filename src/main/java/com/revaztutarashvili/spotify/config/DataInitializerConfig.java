package com.revaztutarashvili.spotify.config;

import com.revaztutarashvili.spotify.entity.Album;
import com.revaztutarashvili.spotify.entity.Song;
import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.enums.Genre;
import com.revaztutarashvili.spotify.enums.Role;
import com.revaztutarashvili.spotify.enums.UserStatus;
import com.revaztutarashvili.spotify.repository.AlbumRepository;
import com.revaztutarashvili.spotify.repository.SongRepository;
import com.revaztutarashvili.spotify.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Configuration
public class DataInitializerConfig {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializerConfig.class);

    @Bean
    @Transactional
    public CommandLineRunner dataInitializer(
            UserRepository userRepository,
            AlbumRepository albumRepository,
            SongRepository songRepository,
            PasswordEncoder passwordEncoder,
            @Value("${spotify.admin.default-password}") String adminPassword) {

        return args -> {
            // create admin
            createAdminUser(userRepository, passwordEncoder, adminPassword);

            // create artists contents
            List<String> artistNames = Arrays.asList(
                    "Kendrick Lamar", "Eminem", "Sade", "MF DOOM", "Space92",
                    "Rihanna", "Coldplay", "Travis Scott", "KayaKata"
            );

            for (String artistName : artistNames) {
                createArtistWithContent(artistName, userRepository, albumRepository, songRepository, passwordEncoder);
            }
        };
    }

    private void createAdminUser(UserRepository userRepository, PasswordEncoder passwordEncoder, String adminPassword) {
        String adminUsername = "admin";
        if (userRepository.findByUsername(adminUsername).isEmpty()) {
            User admin = new User();
            admin.setUsername(adminUsername);
            admin.setEmail("admin@spotify.com");
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            admin.setStatus(UserStatus.ACTIVE);
            admin.setDeleted(false);
            userRepository.save(admin);
            logger.info("Admin user '{}' created successfully.", adminUsername);
        } else {
            logger.info("Admin user '{}' already exists. Skipping creation.", adminUsername);
        }
    }

    private void createArtistWithContent(String artistName, UserRepository userRepository, AlbumRepository albumRepository, SongRepository songRepository, PasswordEncoder passwordEncoder) {
        if (userRepository.findByUsername(artistName).isEmpty()) {
            // create artist
            User artist = new User();
            artist.setUsername(artistName);
            artist.setEmail(artistName.replaceAll("\\s+", "").toLowerCase() + "@spotify.com");
            artist.setPassword(passwordEncoder.encode("password123")); // ყველასთვის ერთიდაიგივე სატესტო პაროლი
            artist.setRole(Role.ARTIST);
            artist.setStatus(UserStatus.ACTIVE);
            User savedArtist = userRepository.save(artist);

            // create albums
            Album album = new Album();
            album.setName(artistName + " - Sample Album");
            album.setArtist(savedArtist);
            album.setReleaseDate(LocalDate.now().minusMonths(6));
            Album savedAlbum = albumRepository.save(album);

            // create songs
            for (int i = 1; i <= 3; i++) {
                Song song = new Song();
                song.setName(artistName + " - Song " + i);
                song.setArtist(savedArtist);
                song.setAlbum(savedAlbum);
                song.setGenre(Genre.HIP_HOP);
                song.setDuration(180 + i * 10);
                song.setReleaseDate(LocalDate.now().minusMonths(6));
                songRepository.save(song);
            }
            logger.info("Created artist '{}' with 1 album and 3 songs.", artistName);
        } else {
            logger.info("Artist '{}' already exists. Skipping creation.", artistName);
        }
    }
}