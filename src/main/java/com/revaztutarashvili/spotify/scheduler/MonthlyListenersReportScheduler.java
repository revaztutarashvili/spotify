package com.revaztutarashvili.spotify.scheduler;

import com.revaztutarashvili.spotify.service.ReportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MonthlyListenersReportScheduler {

    private static final Logger logger = LoggerFactory.getLogger(MonthlyListenersReportScheduler.class);
    private final ReportService reportService;

    public MonthlyListenersReportScheduler(ReportService reportService) {
        this.reportService = reportService;
    }

    @Scheduled(cron = "0 0 19 ? * FRI") // Every Friday at 19:00 (7 PM)
    public void scheduleMonthlyListenersReport() {
        logger.info("Executing scheduled task: Generating Monthly Listeners Report.");
        reportService.generateMonthlyListenersReportForAllArtists();
    }
}