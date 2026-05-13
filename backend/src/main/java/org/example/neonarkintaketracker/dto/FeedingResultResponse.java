package org.example.neonarkintaketracker.dto;

public record FeedingResultResponse(
        Long   creatureId,
        String creatureName,
        String habitatName,
        String feedTime,
        String foodType
) {}
