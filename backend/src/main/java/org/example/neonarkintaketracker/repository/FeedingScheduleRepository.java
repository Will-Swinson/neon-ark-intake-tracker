package org.example.neonarkintaketracker.repository;

import org.example.neonarkintaketracker.entity.FeedingSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalTime;
import java.util.List;

/**
 * Data access for creature feeding schedules.
 * Supports exact-time lookup, which is the primary query used by the CLI (menu option 7).
 */
public interface FeedingScheduleRepository extends JpaRepository<FeedingSchedule, Long> {

    /**
     * Returns all schedules with a feed_time matching the given {@link LocalTime}.
     * An empty list is a valid result — no feedings at that hour is not an error.
     */
    List<FeedingSchedule> findByFeedTime(LocalTime feedTime);
}
