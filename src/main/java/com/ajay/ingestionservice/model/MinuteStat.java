package com.ajay.ingestionservice.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "minute_stats")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MinuteStat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime minuteStart;

    @Column(nullable = false)
    private Long uniqueIdCount;
}
