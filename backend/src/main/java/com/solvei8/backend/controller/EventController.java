package com.solvei8.backend.controller;

import com.solvei8.backend.dto.EventRequestDTO;
import com.solvei8.backend.service.EventIngestionService;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/events")
public class EventController {

    private final EventIngestionService service;

    public EventController(EventIngestionService service) {
        this.service = service;
    }

    @PostMapping("/batch")
    public Map<String, Object> ingestBatch(@RequestBody List<EventRequestDTO> events) {

        int accepted = 0;
        int rejected = 0;
        int deduped = 0;
        int updated = 0;

        List<Map<String, String>> rejections = new ArrayList<>();

        for (EventRequestDTO e : events) {
            String result = service.ingest(e);

            switch (result) {
                case "ACCEPTED" -> accepted++;
                case "REJECTED" -> {
                    rejected++;
                    Map<String, String> r = new HashMap<>();
                    r.put("eventId", e.eventId);
                    r.put("reason", "VALIDATION_FAILED");
                    rejections.add(r);
                }
                case "DEDUPED" -> deduped++;
                case "UPDATED" -> updated++;
            }
        }

        Map<String, Object> response = new HashMap<>();
        response.put("accepted", accepted);
        response.put("rejected", rejected);
        response.put("deduped", deduped);
        response.put("updated", updated);
        response.put("rejections", rejections);

        return response;
    }
}
