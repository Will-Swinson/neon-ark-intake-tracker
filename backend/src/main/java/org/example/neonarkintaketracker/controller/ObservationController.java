package org.example.neonarkintaketracker.controller;

import org.example.neonarkintaketracker.dto.CreatureObservationsResponse;
import org.example.neonarkintaketracker.service.ObservationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Handles observation-related endpoints nested under /api/creatures.
 * Returns a creature summary along with all its observations (CLI menu option 6).
 */
@RestController
@RequestMapping("/api/creatures")
public class ObservationController {

    private final ObservationService observationService;

    public ObservationController(ObservationService observationService) {
        this.observationService = observationService;
    }

    // GET /api/creatures/{id}/observations
    @GetMapping("/{id}/observations")
    public ResponseEntity<CreatureObservationsResponse> getObservations(@PathVariable Long id) {
        return ResponseEntity.ok(observationService.getCreatureWithObservations(id));
    }
}
