package com.solvei8.backend.controller;

import com.solvei8.backend.dto.TopDefectLineDTO;
import com.solvei8.backend.service.TopDefectService;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/stats")
public class TopDefectController {

    private final TopDefectService service;

    public TopDefectController(TopDefectService service) {
        this.service = service;
    }

    @GetMapping("/top-defect-lines")
    public List<TopDefectLineDTO> getTopLines(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam(defaultValue = "10") int limit) {

        return service.getTopLines(
                Instant.parse(from),
                Instant.parse(to),
                limit
        );
    }
}
