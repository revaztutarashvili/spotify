package com.revaztutarashvili.spotify.service.impl;

import com.revaztutarashvili.spotify.aspect.LogExecutionTime;
import com.revaztutarashvili.spotify.dto.response.MessageResponse;
import com.revaztutarashvili.spotify.dto.response.MonthlyListenersReportResponse;
import com.revaztutarashvili.spotify.entity.MonthlyListenersReport;
import com.revaztutarashvili.spotify.entity.User;
import com.revaztutarashvili.spotify.enums.Role;
import com.revaztutarashvili.spotify.mapper.MonthlyListenersReportMapper;
import com.revaztutarashvili.spotify.repository.MonthlyListenersReportRepository;
import com.revaztutarashvili.spotify.repository.SongListenHistoryRepository;
import com.revaztutarashvili.spotify.repository.UserRepository;
import com.revaztutarashvili.spotify.service.ReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ReportServiceImpl implements ReportService {

    private static final Logger logger = LoggerFactory.getLogger(ReportServiceImpl.class);

    private final UserRepository userRepository;
    private final SongListenHistoryRepository listenHistoryRepository;
    private final MonthlyListenersReportRepository reportRepository;
    private final MonthlyListenersReportMapper reportMapper;

    public ReportServiceImpl(UserRepository userRepository, SongListenHistoryRepository listenHistoryRepository, MonthlyListenersReportRepository reportRepository, MonthlyListenersReportMapper reportMapper) {
        this.userRepository = userRepository;
        this.listenHistoryRepository = listenHistoryRepository;
        this.reportRepository = reportRepository;
        this.reportMapper = reportMapper;
    }

    @Override
    @Transactional
    @LogExecutionTime
    public void generateMonthlyListenersReportForAllArtists() {
        logger.info("Starting monthly listeners report generation...");
        List<User> artists = userRepository.findByRoleAndDeleted(Role.ARTIST, false, Pageable.unpaged()).getContent();
        LocalDateTime since = LocalDateTime.now().minusDays(30);

        artists.parallelStream().forEach(artist -> {
            long uniqueListeners = listenHistoryRepository.countUniqueListenersForArtist(artist.getId(), since);

            MonthlyListenersReport report = new MonthlyListenersReport();
            report.setArtist(artist);
            report.setMonthlyListeners(uniqueListeners);
            report.setReportDate(LocalDate.now());
            reportRepository.save(report);
            logger.debug("Generated report for artist {}: {} listeners", artist.getUsername(), uniqueListeners);
        });
        logger.info("Finished monthly listeners report generation for {} artists.", artists.size());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonthlyListenersReportResponse> getAllMonthlyListenersReports() {
        return reportRepository.findAllByOrderByMonthlyListenersDesc().stream()
                .map(reportMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonthlyListenersReportResponse> getArtistMonthlyListenersReport(Long artistId) {
        return reportRepository.findByArtistIdOrderByReportDateDesc(artistId).stream()
                .map(reportMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public MessageResponse triggerManualReportGeneration() {
        // This can be run on a separate thread if needed, but for now, it's a direct call
        generateMonthlyListenersReportForAllArtists();
        return new MessageResponse("Manual report generation triggered successfully.");
    }
}