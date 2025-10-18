package com.revaztutarashvili.spotify.repository;

import com.revaztutarashvili.spotify.entity.MonthlyListenersReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MonthlyListenersReportRepository extends JpaRepository<MonthlyListenersReport, Long> {

    Optional<MonthlyListenersReport> findTopByArtistIdOrderByReportDateDesc(Long artistId);

    List<MonthlyListenersReport> findByReportDate(LocalDate reportDate);

    Optional<MonthlyListenersReport> findTopByOrderByReportDateDesc();

    List<MonthlyListenersReport> findByArtistIdOrderByReportDateDesc(Long artistId);

    List<MonthlyListenersReport> findAllByOrderByMonthlyListenersDesc();
}