package com.revaztutarashvili.spotify.mapper;

import com.revaztutarashvili.spotify.dto.response.ArtistProfileResponse;
import com.revaztutarashvili.spotify.dto.response.ArtistSuggestionResponse;
import com.revaztutarashvili.spotify.dto.response.SongResponse;
import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.enums.Genre;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ArtistMapper {

    public ArtistProfileResponse toArtistProfileResponse(User artist, int albumsCount, int songsCount, long monthlyListeners, List<Genre> topGenres, List<SongResponse> topSongs, List<ArtistSuggestionResponse> similarArtists) {
        if (artist == null) {
            return null;
        }

        ArtistProfileResponse response = new ArtistProfileResponse();
        response.setId(artist.getId());
        response.setUsername(artist.getUsername());
        // response.setBio(artist.getBio()); // Assuming a 'bio' field will be added to User entity for artists
        response.setAlbumsCount(albumsCount);
        response.setSongsCount(songsCount);
        response.setMonthlyListeners(monthlyListeners);
        response.setTopGenres(topGenres);
        response.setTopSongs(topSongs);
        response.setSimilarArtists(similarArtists);

        return response;
    }

    public ArtistSuggestionResponse toArtistSuggestionResponse(User artist) {
        if(artist == null) {
            return null;
        }

        ArtistSuggestionResponse response = new ArtistSuggestionResponse();
        response.setId(artist.getId());
        response.setUsername(artist.getUsername());
        response.setTopGenres(artist.getFavoriteGenres()); // Using favorite genres as a placeholder for top genres

        return response;
    }
}