package com.ajay.ingestionservice.controller;

import com.ajay.ingestionservice.service.IngestionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/space")
@RequiredArgsConstructor
@Slf4j
public class IngestionController {

    private final IngestionService ingestionService;

    @GetMapping("/accept")
    public Mono<String> accept(@RequestParam String id,
                               @RequestParam(required = false) String endpoint) {

        return ingestionService.processRequest(id, endpoint)
                .onErrorResume(ex -> {
                    log.error("Request failed", ex);
                    return Mono.just("failed");
                });
    }
}
