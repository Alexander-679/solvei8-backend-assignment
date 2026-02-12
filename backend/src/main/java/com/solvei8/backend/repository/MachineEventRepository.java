package com.solvei8.backend.repository;

import com.solvei8.backend.model.MachineEvent;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.*;

public interface MachineEventRepository extends JpaRepository<MachineEvent, Long> {

    Optional<MachineEvent> findByEventId(String eventId);

    @Query("""
        SELECT e FROM MachineEvent e
        WHERE e.machineId = :machineId
        AND e.eventTime >= :start
        AND e.eventTime < :end
    """)
    List<MachineEvent> findEventsInWindow(
            @Param("machineId") String machineId,
            @Param("start") Instant start,
            @Param("end") Instant end
    );

    @Query("""
        SELECT e.machineId,
               SUM(CASE WHEN e.defectCount != -1 THEN e.defectCount ELSE 0 END),
               COUNT(e)
        FROM MachineEvent e
        WHERE e.eventTime >= :from AND e.eventTime < :to
        GROUP BY e.machineId
    """)
    List<Object[]> defectStats(
            @Param("from") Instant from,
            @Param("to") Instant to
    );
}
