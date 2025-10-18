package com.revaztutarashvili.spotify.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "monthly_listeners_reports")
public class MonthlyListenersReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter @Setter
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artist_id", nullable = false)
    @Getter @Setter
    private User artist;

    @Column(nullable = false)
    @Getter @Setter
    private Long monthlyListeners;

    @Column(nullable = false)
    @Getter @Setter
    private LocalDate reportDate;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    @Getter
    private LocalDateTime createdAt;


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        MonthlyListenersReport that = (MonthlyListenersReport) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}