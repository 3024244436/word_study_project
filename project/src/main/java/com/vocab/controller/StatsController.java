package com.vocab.controller;

import com.vocab.security.SecurityUtil;
import com.vocab.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService service;

    public StatsController(StatsService service) {
        this.service = service;
    }

    @GetMapping
    public Map<String, Object> stats() {
        return service.stats(SecurityUtil.currentUserId());
    }
}
