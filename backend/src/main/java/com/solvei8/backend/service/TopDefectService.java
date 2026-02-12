package com.solvei8.backend.service;

import com.solvei8.backend.dto.TopDefectLineDTO;
import com.solvei8.backend.repository.MachineEventRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class TopDefectService {

    private final MachineEventRepository repo;

    public TopDefectService(MachineEventRepository repo) {
        this.repo = repo;
    }

    public List<TopDefectLineDTO> getTopLines(Instant from, Instant to, int limit) {

        List<Object[]> rows = repo.defectStats(from, to);

        List<TopDefectLineDTO> list = new ArrayList<>();

        for (Object[] r : rows) {
            String machineId = (String) r[0];
            long defects = (long) r[1];
            long count = (long) r[2];

            double percent = count == 0 ? 0 : (defects * 100.0) / count;

            TopDefectLineDTO dto = new TopDefectLineDTO();
            dto.lineId = machineId;
            dto.totalDefects = defects;
            dto.eventCount = count;
            dto.defectsPercent = Math.round(percent * 100.0) / 100.0;

            list.add(dto);
        }

        list.sort((a,b) -> Double.compare(b.defectsPercent, a.defectsPercent));

        return list.stream().limit(limit).toList();
    }
}
