package org.example.neonarkintaketracker.repository;

import org.example.neonarkintaketracker.entity.Observation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Data access for creature observations.
 * Spring Data JPA derives the query from the method name — no custom SQL needed.
 */
public interface ObservationRepository extends JpaRepository<Observation, Long> {

    /**
     * Returns all observations for the given creature, newest first.
     * Used by {@link org.example.neonarkintaketracker.service.ObservationService} to build
     * the observation table shown in CLI menu option 6.
     */
    List<Observation> findByCreatureIdOrderByObservedAtDesc(Long creatureId);
}
