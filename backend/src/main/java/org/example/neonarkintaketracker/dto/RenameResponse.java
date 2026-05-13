package org.example.neonarkintaketracker.dto;

public record RenameResponse(
        Long   id,
        String oldName,
        String newName,
        String habitatName
) {}
