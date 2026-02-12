package com.solvei8.backend;

import com.solvei8.backend.dto.EventRequestDTO;
import com.solvei8.backend.repository.MachineEventRepository;
import com.solvei8.backend.service.EventIngestionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class EventIngestionTests {

    @Autowired
    private EventIngestionService service;

    @Autowired
    private MachineEventRepository repo;

    private EventRequestDTO create(String id, long duration, int defects) {
        EventRequestDTO e = new EventRequestDTO();
        e.eventId = id;
        e.machineId = "M1";
        e.eventTime = Instant.now().minusSeconds(60);   // valid past time
        e.durationMs = duration;
        e.defectCount = defects;
        return e;
    }

    @BeforeEach
    void cleanDb() {
        repo.deleteAll();
    }

    // 1. Identical duplicate → deduped
    @Test
    void identicalEventIsDeduped() {
        EventRequestDTO e = create("E1", 1000, 1);
        service.ingest(e);
        String r = service.ingest(e);

        assertEquals("DEDUPED", r);
    }

    // 2. Different payload → update
    @Test
    void differentPayloadUpdatesEvent() {
        EventRequestDTO e1 = create("E2", 1000, 1);
        service.ingest(e1);

        EventRequestDTO e2 = create("E2", 2000, 2);
        String r = service.ingest(e2);

        assertEquals("UPDATED", r);
    }

    // 3. Invalid duration rejected
    @Test
    void invalidDurationRejected() {
        EventRequestDTO e = create("E3", -5, 1);
        String r = service.ingest(e);

        assertEquals("REJECTED", r);
    }

    // 4. Future event rejected
    @Test
    void futureEventRejected() {
        EventRequestDTO e = create("E4", 1000, 1);
        e.eventTime = Instant.now().plusSeconds(3600);

        String r = service.ingest(e);

        assertEquals("REJECTED", r);
    }

    // 5. defectCount = -1 ignored in defect totals
    @Test
    void defectMinusOneIgnored() {
        EventRequestDTO e = create("E5", 1000, -1);
        service.ingest(e);

        long total = repo.findAll()
                .stream()
                .filter(x -> x.getDefectCount() != -1)
                .mapToLong(x -> x.getDefectCount())
                .sum();

        assertEquals(0, total);
    }

    // 6. start inclusive, end exclusive
    @Test
    void timeWindowInclusiveExclusive() {
        EventRequestDTO e = create("E6", 1000, 1);
        e.eventTime = Instant.parse("2026-01-12T10:00:00Z");
        service.ingest(e);

        long inside = repo.findEventsInWindow(
                "M1",
                Instant.parse("2026-01-12T10:00:00Z"),
                Instant.parse("2026-01-12T10:01:00Z")
        ).size();

        long outside = repo.findEventsInWindow(
                "M1",
                Instant.parse("2026-01-12T10:01:00Z"),
                Instant.parse("2026-01-12T11:00:00Z")
        ).size();

        assertEquals(1, inside);
        assertEquals(0, outside);
    }

    // 7. Update happens when receivedTime is newer
    @Test
    void newerReceivedTimeUpdates() throws InterruptedException {
        EventRequestDTO e1 = create("E7", 1000, 1);
        service.ingest(e1);

        Thread.sleep(50); // ensure newer receivedTime

        EventRequestDTO e2 = create("E7", 2000, 2);
        String r = service.ingest(e2);

        assertEquals("UPDATED", r);
    }

    // 8. Thread-safety test
    @Test
    void concurrentIngestionIsSafe() throws Exception {
        ExecutorService exec = Executors.newFixedThreadPool(10);

        for (int i = 0; i < 10; i++) {
            exec.submit(() -> {
                EventRequestDTO e = create("E8", 1000, 1);
                service.ingest(e);
            });
        }

        exec.shutdown();
        exec.awaitTermination(5, TimeUnit.SECONDS);

        assertEquals(1, repo.count());
    }
}
