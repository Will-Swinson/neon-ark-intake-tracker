package org.example.neonarkintaketracker.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * A timestamped field note recorded by a staff member about a specific creature.
 * Observations are append-only — staff add notes; records are never edited or deleted.
 * Ordered by observedAt descending when displayed in the CLI.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "observations")
public class Observation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "creature_id", nullable = false)
    private Creature creature;

    @ManyToOne(optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String notes;

    @Column(name = "observed_at", nullable = false)
    private LocalDateTime observedAt;
}
