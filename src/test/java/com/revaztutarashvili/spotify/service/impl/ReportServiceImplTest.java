package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.entity.MonthlyListenersReport;
import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.enums.Role;
import com.revaztutarashvili.spotify.repository.MonthlyListenersReportRepository;
import com.revaztutarashvili.spotify.repository.SongListenHistoryRepository;
import com.revaztutarashvili.spotify.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReportServiceImplTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private SongListenHistoryRepository listenHistoryRepository;
    @Mock
    private MonthlyListenersReportRepository reportRepository;

    @InjectMocks
    private ReportServiceImpl reportService;

    @Test
    @DisplayName("რეპორტების გენერაცია ყველა არტისტისთვის")
    void generateMonthlyListenersReportForAllArtists_Success() {
        // Arrange
        User artist1 = new User();
        artist1.setId(1L);
        User artist2 = new User();
        artist2.setId(2L);
        Page<User> artistsPage = new PageImpl<>(Arrays.asList(artist1, artist2));

        when(userRepository.findByRoleAndDeleted(Role.ARTIST, false, Pageable.unpaged())).thenReturn(artistsPage);
        when(listenHistoryRepository.countUniqueListenersForArtist(eq(1L), any(LocalDateTime.class))).thenReturn(150L);
        when(listenHistoryRepository.countUniqueListenersForArtist(eq(2L), any(LocalDateTime.class))).thenReturn(200L);

        // Act
        reportService.generateMonthlyListenersReportForAllArtists();

        // Assert
        verify(reportRepository, times(2)).save(any(MonthlyListenersReport.class));
    }
}