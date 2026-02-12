package com.solvei8.backend.service;

import com.solvei8.backend.dto.EventRequestDTO;
import com.solvei8.backend.model.MachineEvent;
import com.solvei8.backend.repository.MachineEventRepository;
import com.solvei8.backend.util.HashUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class EventIngestionService {

    private final MachineEventRepository repo;

    public EventIngestionService(MachineEventRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public String ingest(EventRequestDTO dto) {

        Instant now = Instant.now();

        if (dto.durationMs < 0 || dto.durationMs > 21600000) {
            return "REJECTED";
        }

        if (dto.eventTime.isAfter(now.plusSeconds(900))) {
            return "REJECTED";
        }

        String hash = HashUtil.hash(dto);

        Optional<MachineEvent> existingOpt = repo.findByEventId(dto.eventId);

       
        if (existingOpt.isEmpty()) {
            MachineEvent e = toEntity(dto, hash);
            repo.save(e);
            return "ACCEPTED";
        }

        MachineEvent existing = existingOpt.get();


        if (existing.getPayloadHash().equals(hash)) {
            return "DEDUPED";
        }

        if (now.isAfter(existing.getReceivedTime())) {
            update(existing, dto, hash);
            return "UPDATED";
        }

        return "IGNORED";
    }

    private MachineEvent toEntity(EventRequestDTO dto, String hash) {
        MachineEvent e = new MachineEvent();
        e.setEventId(dto.eventId);
        e.setMachineId(dto.machineId);
        e.setEventTime(dto.eventTime);
        e.setReceivedTime(Instant.now());
        e.setDurationMs(dto.durationMs);
        e.setDefectCount(dto.defectCount);
        e.setPayloadHash(hash);
        return e;
    }

    private void update(MachineEvent e, EventRequestDTO dto, String hash) {
        e.setEventTime(dto.eventTime);
        e.setReceivedTime(Instant.now());
        e.setDurationMs(dto.durationMs);
        e.setDefectCount(dto.defectCount);
        e.setPayloadHash(hash);
        repo.save(e);
    }
}
