package org.example.neonarkintaketracker.dto;

import java.time.LocalDateTime;

public record ObservationSummary(
        Long          id,
        String        notes,
        String        authorName,
        LocalDateTime observedAt
) {}
