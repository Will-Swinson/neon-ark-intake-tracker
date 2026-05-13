package org.example.neonarkintaketracker.service;

import org.example.neonarkintaketracker.dto.CreatureObservationsResponse;
import org.example.neonarkintaketracker.dto.ObservationSummary;
import org.example.neonarkintaketracker.entity.Creature;
import org.example.neonarkintaketracker.entity.Observation;
import org.example.neonarkintaketracker.exception.NotFoundException;
import org.example.neonarkintaketracker.repository.CreatureRepository;
import org.example.neonarkintaketracker.repository.ObservationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Retrieves a creature together with all of its observations.
 * Observations are ordered newest-first; status is derived from removedAt at query time.
 */
@Service
public class ObservationService {

    private final CreatureRepository creatureRepository;
    private final ObservationRepository observationRepository;

    public ObservationService(CreatureRepository creatureRepository,
                              ObservationRepository observationRepository) {
        this.creatureRepository    = creatureRepository;
        this.observationRepository = observationRepository;
    }

    public CreatureObservationsResponse getCreatureWithObservations(Long id) {
        Creature creature = creatureRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Creature with id " + id + " not found"));

        List<Observation> observations = observationRepository.findByCreatureIdOrderByObservedAtDesc(id);

        List<ObservationSummary> summaries = observations.stream()
                .map(o -> new ObservationSummary(
                        o.getId(),
                        o.getNotes(),
                        o.getUser().getFullName(),
                        o.getObservedAt()
                ))
                .toList();

        // Status is derived at runtime — no separate status column in the DB.
        // A null removedAt means the creature is still active.
        String status = creature.getRemovedAt() == null ? "ACTIVE" : "REMOVED";

        return new CreatureObservationsResponse(
                creature.getId(),
                creature.getName(),
                creature.getSpecies(),
                creature.getHabitat().getLocation(),
                status,
                summaries
        );
    }
}
