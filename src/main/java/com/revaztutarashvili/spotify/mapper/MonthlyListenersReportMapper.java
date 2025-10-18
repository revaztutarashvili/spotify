package com.revaztutarashvili.spotify.mapper;

import com.revaztutarashvili.spotify.dto.response.MonthlyListenersReportResponse;
import com.revaztutarashvili.spotify.entity.MonthlyListenersReport;
import org.springframework.stereotype.Component;

@Component
public class MonthlyListenersReportMapper {

    public MonthlyListenersReportResponse toResponse(MonthlyListenersReport report) {
        if (report == null) {
            return null;
        }

        MonthlyListenersReportResponse response = new MonthlyListenersReportResponse();
        response.setMonthlyListeners(report.getMonthlyListeners());
        response.setReportDate(report.getReportDate());
        if (report.getArtist() != null) {
            response.setArtistId(report.getArtist().getId());
            response.setArtistName(report.getArtist().getUsername());
        }
        return response;
    }
}