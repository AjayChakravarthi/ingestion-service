package com.ajay.ingestionservice.controller;

import com.ajay.ingestionservice.model.MinuteStat;
import com.ajay.ingestionservice.repository.MinuteStatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequestMapping("/api/metrics")
@RequiredArgsConstructor
public class MetricsController {

    private final MinuteStatRepository minuteStatRepository;

    @GetMapping("/minutes")
    public Flux<MinuteStat> getAllMinuteMetrics() {
        List<MinuteStat> stats = minuteStatRepository.findAll();
        return Flux.fromIterable(stats);
    }
}
