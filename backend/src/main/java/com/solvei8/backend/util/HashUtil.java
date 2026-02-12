package com.solvei8.backend.util;

import com.solvei8.backend.dto.EventRequestDTO;

public class HashUtil {

    public static String hash(EventRequestDTO e) {
        String raw = e.eventId + e.machineId + e.eventTime
                   + e.durationMs + e.defectCount;
        return Integer.toHexString(raw.hashCode());
    }
}
