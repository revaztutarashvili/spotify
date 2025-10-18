package com.revaztutarashvili.spotify.service;

import com.revaztutarashvili.spotify.dto.response.MessageResponse;
import com.revaztutarashvili.spotify.dto.response.MonthlyListenersReportResponse;

import java.util.List;

public interface ReportService {
    void generateMonthlyListenersReportForAllArtists();
    List<MonthlyListenersReportResponse> getAllMonthlyListenersReports();
    List<MonthlyListenersReportResponse> getArtistMonthlyListenersReport(Long artistId);
    MessageResponse triggerManualReportGeneration();
}