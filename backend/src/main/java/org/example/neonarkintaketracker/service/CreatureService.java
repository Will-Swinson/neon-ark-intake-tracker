package org.example.neonarkintaketracker.service;

import org.example.neonarkintaketracker.dto.CreatureRequest;
import org.example.neonarkintaketracker.dto.CreatureResponse;
import org.example.neonarkintaketracker.entity.Creature;
import org.example.neonarkintaketracker.repository.CreatureRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/*
 * Thin service for now.
 * Keeps the controller clean and gives us a place to add
 * validation, DTO mapping, and business rules later.
 */
@Service
public class CreatureService {

  private final CreatureRepository repository;

  public CreatureService(CreatureRepository repository) {
    this.repository = repository;
  }

  /*
   * Return every creature currently in the database.
   * This is the "Read" operation for GET /api/creatures
   */
  public List<Creature> getAllCreatures() {
    return repository.findAll();
  }

  public Optional<Creature> getCreatureById(Long id) {
    return repository.findById(id);
  }

//   public CreatureResponse createCreature(CreatureRequest req) {

//   // 1) Map request DTO -> entity
//   Creature creature = new Creature();
//   // creature.setName(req.getName());
//   // creature.setSpecies(req.getSpecies());
//   // creature.setDangerLevel(req.getDangerLevel());
//   // creature.setCondition(req.getCondition());

//   // 2) Optional: verify habitatId exists, then set relationship
//   // Habitat habitat = habitatRepository.findById(req.getHabitatId()) ...
//   // creature.setHabitat(habitat);

//   // 3) Save (DB assigns id, timestamps, etc.)
//   Creature saved = repository.save(creature);

//   // 4) Map entity -> response DTO
//   CreatureResponse res = new CreatureResponse();
//   // res.setId(saved.getId());
//   // res.setName(saved.getName());
//   // res.setSpecies(saved.getSpecies());
//   // res.setDangerLevel(saved.getDangerLevel());
//   // res.setCondition(saved.getCondition());
//   // res.setCreatedAt(saved.getCreatedAt());

//   return res;
// }
}
