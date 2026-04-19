package org.example.neonarkintaketracker.dto;

import java.time.LocalDateTime;

/**
 * DTO for READ responses.
 * Returns only safe, client-facing fields — never the raw entity.
 */
public record CreatureResponse(
        Long id,
        String name,
        String species,
        String dangerLevel,
        String condition,
        String notes,
        HabitatResponse habitat,
        LocalDateTime createdAt,
        LocalDateTime removedAt
) {}
