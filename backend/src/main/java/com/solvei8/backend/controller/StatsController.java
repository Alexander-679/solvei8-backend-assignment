package com.solvei8.backend.controller;

import com.solvei8.backend.dto.StatsResponseDTO;
import com.solvei8.backend.service.StatsService;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/stats")
public class StatsController {

    private final StatsService service;

    public StatsController(StatsService service) {
        this.service = service;
    }

    @GetMapping
    public StatsResponseDTO getStats(
            @RequestParam String machineId,
            @RequestParam String start,
            @RequestParam String end) {

        Instant startTime = Instant.parse(start);
        Instant endTime = Instant.parse(end);

        return service.getStats(machineId, startTime, endTime);
    }
}
