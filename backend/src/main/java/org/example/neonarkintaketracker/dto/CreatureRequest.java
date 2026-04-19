package org.example.neonarkintaketracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * DTO for CREATE requests at POST /api/creatures.
 * id and createdAt are excluded — the database manages those.
 */
public record CreatureRequest(
        @NotBlank String name,
        @NotBlank String species,
        @NotBlank String dangerLevel,
        @NotBlank String condition,
        String notes,
        @NotNull Long habitatId
) {}
