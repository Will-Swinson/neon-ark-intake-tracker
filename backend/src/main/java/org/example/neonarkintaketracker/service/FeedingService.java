package org.example.neonarkintaketracker.service;

import org.example.neonarkintaketracker.dto.FeedingResultResponse;
import org.example.neonarkintaketracker.repository.FeedingScheduleRepository;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Looks up all feeding schedules matching a given wall-clock time.
 * The time parameter is validated and parsed here; invalid formats throw
 * {@link IllegalArgumentException} which the global handler maps to HTTP 400.
 */
@Service
public class FeedingService {

    private final FeedingScheduleRepository feedingScheduleRepository;

    public FeedingService(FeedingScheduleRepository feedingScheduleRepository) {
        this.feedingScheduleRepository = feedingScheduleRepository;
    }

    public List<FeedingResultResponse> findByTime(String timeParam) {
        LocalTime feedTime;
        try {
            feedTime = LocalTime.parse(timeParam); // expects HH:MM or HH:MM:SS
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Time must be in HH:MM format (e.g., 08:00)");
        }

        return feedingScheduleRepository.findByFeedTime(feedTime).stream()
                .map(fs -> new FeedingResultResponse(
                        fs.getCreature().getId(),
                        fs.getCreature().getName(),
                        fs.getCreature().getHabitat().getLocation(),
                        fs.getFeedTime().toString(),
                        fs.getFoodType()
                ))
                .toList();
    }
}
