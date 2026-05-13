package org.example.neonarkintaketracker.service;

import org.example.neonarkintaketracker.dto.CreatureRequest;
import org.example.neonarkintaketracker.dto.CreatureResponse;
import org.example.neonarkintaketracker.dto.HabitatResponse;
import org.example.neonarkintaketracker.dto.RenameResponse;
import org.example.neonarkintaketracker.dto.UpdateNameRequest;
import org.example.neonarkintaketracker.entity.Creature;
import org.example.neonarkintaketracker.entity.Habitat;
import org.example.neonarkintaketracker.exception.NotFoundException;
import org.example.neonarkintaketracker.repository.CreatureRepository;
import org.example.neonarkintaketracker.repository.HabitatRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic for creature management: list, view, create, rename, and soft-delete.
 * Soft delete sets removedAt rather than erasing the row, preserving full history.
 * Status (ACTIVE / REMOVED) is derived from removedAt at response-mapping time.
 */
@Service
public class CreatureService {

    private final CreatureRepository creatureRepository;
    private final HabitatRepository habitatRepository;

    public CreatureService(CreatureRepository creatureRepository, HabitatRepository habitatRepository) {
        this.creatureRepository = creatureRepository;
        this.habitatRepository = habitatRepository;
    }

    // GET /api/creatures — active only by default; pass includeRemoved=true to see all
    public List<CreatureResponse> getAllCreatures(boolean includeRemoved) {
        return creatureRepository.findAll().stream()
                .filter(c -> includeRemoved || c.getRemovedAt() == null)
                .map(this::toResponse)
                .toList();
    }

    // GET /api/creatures/{id}
    public CreatureResponse getCreatureById(Long id) {
        Creature creature = creatureRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Creature with id " + id + " not found"));
        return toResponse(creature);
    }

    // POST /api/creatures
    public CreatureResponse createCreature(CreatureRequest req) {
        Habitat habitat = habitatRepository.findById(req.habitatId())
                .orElseThrow(() -> new NotFoundException("Habitat with id " + req.habitatId() + " not found"));

        Creature creature = new Creature();
        creature.setName(req.name());
        creature.setSpecies(req.species());
        creature.setDangerLevel(req.dangerLevel());
        creature.setCondition(req.condition());
        creature.setNotes(req.notes());
        creature.setHabitat(habitat);
        creature.setCreatedAt(LocalDateTime.now());

        return toResponse(creatureRepository.save(creature));
    }

    // DELETE /api/creatures/{id} — soft delete, record is preserved
    public CreatureResponse removeCreature(Long id) {
        Creature creature = creatureRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Creature with id " + id + " not found"));

        if (creature.getRemovedAt() != null) {
            // Already removed — return current state without modifying the record (idempotent).
            return toResponse(creature);
        }

        creature.setRemovedAt(LocalDateTime.now());
        return toResponse(creatureRepository.save(creature));
    }

    // PUT /api/creatures/{id}/name
    public RenameResponse updateName(Long id, UpdateNameRequest req) {
        Creature creature = creatureRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Creature with id " + id + " not found"));

        String oldName = creature.getName();
        creature.setName(req.name());
        Creature saved = creatureRepository.save(creature);

        return new RenameResponse(
                saved.getId(),
                oldName,
                saved.getName(),
                saved.getHabitat().getLocation()
        );
    }

    private CreatureResponse toResponse(Creature c) {
        HabitatResponse habitat = new HabitatResponse(
                c.getHabitat().getId(),
                c.getHabitat().getBiome(),
                c.getHabitat().getLocation()
        );
        return new CreatureResponse(
                c.getId(),
                c.getName(),
                c.getSpecies(),
                c.getDangerLevel(),
                c.getCondition(),
                c.getNotes(),
                habitat,
                c.getCreatedAt(),
                c.getRemovedAt()
        );
    }
}
