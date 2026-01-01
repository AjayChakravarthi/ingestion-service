package com.ajay.ingestionservice.service;

import com.ajay.ingestionservice.model.MinuteStat;
import com.ajay.ingestionservice.repository.MinuteStatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
@RequiredArgsConstructor
public class AggregationService {

    private final ReactiveStringRedisTemplate redisTemplate;
    private final MinuteStatRepository repository;

    private static final String KEY_PREFIX = "seen:";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmm");

    @Scheduled(cron = "0 * * * * *")
    public void aggregatePreviousMinute() {

        LocalDateTime minute = LocalDateTime.now(ZoneId.of("UTC"))
                .minusMinutes(1)
                .withSecond(0)
                .withNano(0);

        String key = KEY_PREFIX + minute.format(FORMATTER);

        Long count = redisTemplate.opsForSet().size(key).block();

        if (count != null) {
            log.info("{} -> {} unique ids", minute, count);

            repository.save(
                    MinuteStat.builder()
                            .minuteStart(minute)
                            .uniqueIdCount(count)
                            .build()
            );
        }
    }
}
