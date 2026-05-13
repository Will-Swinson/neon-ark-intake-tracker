package org.example.neonarkintaketracker.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalTime;
import java.time.LocalDateTime;

/**
 * Defines when and what a creature should be fed.
 * The CLI uses feedTime (HH:MM) to look up all creatures requiring feeding at a given time.
 * Multiple schedules per creature are allowed (e.g., morning and evening feedings).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "feeding_schedules")
public class FeedingSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "creature_id", nullable = false)
    private Creature creature;

    @Column(name = "feed_time", nullable = false)
    private LocalTime feedTime;

    @Column(name = "food_type", length = 100)
    private String foodType;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
