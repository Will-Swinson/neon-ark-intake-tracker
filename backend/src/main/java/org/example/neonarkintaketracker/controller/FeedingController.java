package org.example.neonarkintaketracker.controller;

import org.example.neonarkintaketracker.dto.FeedingResultResponse;
import org.example.neonarkintaketracker.service.FeedingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Handles feeding schedule lookups by time (CLI menu option 7).
 * The required {@code time} query param must be in HH:MM format; missing or blank
 * values are rejected with 400 before reaching the service layer.
 */
@RestController
@RequestMapping("/api/feedings")
public class FeedingController {

    private final FeedingService feedingService;

    public FeedingController(FeedingService feedingService) {
        this.feedingService = feedingService;
    }

    // GET /api/feedings?time={HH:MM}
    @GetMapping
    public ResponseEntity<List<FeedingResultResponse>> findByTime(
            @RequestParam(required = false) String time) {
        if (time == null || time.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(feedingService.findByTime(time));
    }
}
