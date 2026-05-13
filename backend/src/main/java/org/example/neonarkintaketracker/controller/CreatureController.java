package org.example.neonarkintaketracker.controller;

import org.example.neonarkintaketracker.dto.CreatureRequest;
import org.example.neonarkintaketracker.dto.CreatureResponse;
import org.example.neonarkintaketracker.dto.RenameResponse;
import org.example.neonarkintaketracker.dto.UpdateNameRequest;
import org.example.neonarkintaketracker.service.CreatureService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

/**
 * Core CRUD controller for creature management (CLI menu options 1–5).
 * All destructive operations (delete, rename) are intentionally non-reversible
 * from this layer — soft delete is used; history is always preserved.
 */
@RestController
@RequestMapping("/api/creatures")
public class CreatureController {

    private final CreatureService service;

    public CreatureController(CreatureService service) {
        this.service = service;
    }

    // GET /api/creatures
    @GetMapping
    public ResponseEntity<List<CreatureResponse>> getAllCreatures(
            @RequestParam(defaultValue = "false") boolean includeRemoved) {
        return ResponseEntity.ok(service.getAllCreatures(includeRemoved));
    }

    // GET /api/creatures/{id}
    @GetMapping("/{id}")
    public ResponseEntity<CreatureResponse> getCreatureById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getCreatureById(id));
    }

    // POST /api/creatures
    @PostMapping
    public ResponseEntity<CreatureResponse> create(@Valid @RequestBody CreatureRequest req) {
        return ResponseEntity.status(201).body(service.createCreature(req));
    }

    // DELETE /api/creatures/{id} — soft delete, record is never erased
    @DeleteMapping("/{id}")
    public ResponseEntity<CreatureResponse> remove(@PathVariable Long id) {
        return ResponseEntity.ok(service.removeCreature(id));
    }

    // PUT /api/creatures/{id}/name
    @PutMapping("/{id}/name")
    public ResponseEntity<RenameResponse> updateName(
            @PathVariable Long id,
            @Valid @RequestBody UpdateNameRequest req) {
        return ResponseEntity.ok(service.updateName(id, req));
    }
}
