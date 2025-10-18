package com.revaztutarashvili.spotify.controller;

import com.revaztutarashvili.spotify.dto.response.MessageResponse;
import com.revaztutarashvili.spotify.dto.response.MonthlyListenersReportResponse;
import com.revaztutarashvili.spotify.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportController {

    private final ReportService reportService;

    public AdminReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/monthly-listeners")
    public ResponseEntity<List<MonthlyListenersReportResponse>> getAllMonthlyListenersReports() {
        return ResponseEntity.ok(reportService.getAllMonthlyListenersReports());
    }

    @GetMapping("/monthly-listeners/{artistId}")
    public ResponseEntity<List<MonthlyListenersReportResponse>> getArtistMonthlyListenersReport(@PathVariable Long artistId) {
        return ResponseEntity.ok(reportService.getArtistMonthlyListenersReport(artistId));
    }

    @PostMapping("/monthly-listeners/generate")
    public ResponseEntity<MessageResponse> manualTrigger() {
        return ResponseEntity.ok(reportService.triggerManualReportGeneration());
    }
}