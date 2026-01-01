package com.ajay.ingestionservice.service;

import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.ReactiveStringRedisTemplate;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class IngestionService {

    private final ReactiveStringRedisTemplate redisTemplate;
    private final WebClient webClient;

    private static final String KEY_PREFIX = "seen:";
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMddHHmm");

    public IngestionService(ReactiveStringRedisTemplate redisTemplate,
                            @Value("${app.http-client.connect-timeout-ms}") int connectTimeout,
                            @Value("${app.http-client.read-timeout-ms}") int readTimeout) {

        this.redisTemplate = redisTemplate;

        HttpClient httpClient = HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, connectTimeout)
                .responseTimeout(Duration.ofMillis(readTimeout))
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(readTimeout, TimeUnit.MILLISECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(readTimeout, TimeUnit.MILLISECONDS)));

        this.webClient = WebClient.builder()
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }

    public Mono<String> processRequest(String id, String endpoint) {

        String key = currentMinuteKey();

        Mono<Long> redisOp = redisTemplate.opsForSet()
                .add(key, id)
                .flatMap(v -> redisTemplate.expire(key, Duration.ofMinutes(5)).thenReturn(v));

        if (endpoint != null && !endpoint.isBlank()) {
            callExternal(endpoint);
        }

        return redisOp.thenReturn("ok");
    }

    private void callExternal(String url) {
        webClient.get()
                .uri(url)
                .retrieve()
                .toBodilessEntity()
                .doOnSuccess(res ->
                        log.info("External call success: {} -> {}", url, res.getStatusCode()))
                .doOnError(err ->
                        log.error("External call failed: {} -> {}", url, err.getMessage()))
                .subscribe();
    }

    private String currentMinuteKey() {
        return KEY_PREFIX + LocalDateTime.now(ZoneId.of("UTC")).format(FORMATTER);
    }
}
