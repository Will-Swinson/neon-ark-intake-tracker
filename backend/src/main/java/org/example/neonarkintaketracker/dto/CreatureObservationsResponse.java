package org.example.neonarkintaketracker.dto;

import java.util.List;

public record CreatureObservationsResponse(
        Long                    id,
        String                  name,
        String                  species,
        String                  habitatName,
        String                  status,
        List<ObservationSummary> observations
) {}
