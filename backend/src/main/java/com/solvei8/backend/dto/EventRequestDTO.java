package com.solvei8.backend.dto;

import java.time.Instant;

public class EventRequestDTO {
    public String eventId;
    public String machineId;
    public Instant eventTime;
    public long durationMs;
    public int defectCount;
}
