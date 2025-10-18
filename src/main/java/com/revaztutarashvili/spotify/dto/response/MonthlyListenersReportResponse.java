package com.revaztutarashvili.spotify.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class MonthlyListenersReportResponse {
    private Long artistId;
    private String artistName;
    private Long monthlyListeners;
    private LocalDate reportDate;
}