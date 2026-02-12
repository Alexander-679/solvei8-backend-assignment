package com.solvei8.backend.service;

import com.solvei8.backend.dto.StatsResponseDTO;
import com.solvei8.backend.model.MachineEvent;
import com.solvei8.backend.repository.MachineEventRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.Duration;
import java.util.List;

@Service
public class StatsService {

    private final MachineEventRepository repo;

    public StatsService(MachineEventRepository repo) {
        this.repo = repo;
    }

    public StatsResponseDTO getStats(String machineId, Instant start, Instant end) {

        List<MachineEvent> events = repo.findEventsInWindow(machineId, start, end);

        long eventCount = events.size();
        long defectCount = events.stream()
                .filter(e -> e.getDefectCount() != -1)
                .mapToLong(e -> e.getDefectCount())
                .sum();

        double hours = Duration.between(start, end).toSeconds() / 3600.0;
        double avg = hours == 0 ? 0 : defectCount / hours;

        StatsResponseDTO dto = new StatsResponseDTO();
        dto.machineId = machineId;
        dto.start = start.toString();
        dto.end = end.toString();
        dto.eventsCount = eventCount;
        dto.defectsCount = defectCount;
        dto.avgDefectRate = Math.round(avg * 100.0) / 100.0;
        dto.status = avg < 2.0 ? "Healthy" : "Warning";

        return dto;
    }
}
