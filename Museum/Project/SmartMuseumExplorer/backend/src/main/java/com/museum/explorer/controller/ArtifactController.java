package com.museum.explorer.controller;

import com.museum.explorer.dto.ArtifactDTO;
import com.museum.explorer.service.ArtifactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Artifact endpoints.
 * Visitor: GET endpoints (public access)
 * Admin: POST, PUT, DELETE endpoints
 */
@RestController
@CrossOrigin(origins = "*")  // Allow JavaFX frontend to connect
public class ArtifactController {

    @Autowired
    private ArtifactService artifactService;

    // ---- VISITOR ENDPOINTS ----

    /**
     * GET /artifacts - Get all artifacts
     */
    @GetMapping("/artifacts")
    public ResponseEntity<List<ArtifactDTO>> getAllArtifacts() {
        List<ArtifactDTO> artifacts = artifactService.getAllArtifacts();
        return ResponseEntity.ok(artifacts);
    }

    /**
     * GET /artifacts/{id} - Get a single artifact by ID
     */
    @GetMapping("/artifacts/{id}")
    public ResponseEntity<ArtifactDTO> getArtifactById(@PathVariable Long id) {
        ArtifactDTO artifact = artifactService.getArtifactById(id);
        if (artifact == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(artifact);
    }

    /**
     * GET /artifacts/search?keyword=xxx - Search artifacts
     */
    @GetMapping("/artifacts/search")
    public ResponseEntity<List<ArtifactDTO>> searchArtifacts(
            @RequestParam String keyword) {
        List<ArtifactDTO> results = artifactService.searchArtifacts(keyword);
        return ResponseEntity.ok(results);
    }

    /**
     * GET /artifacts/category/{categoryId} - Filter by category
     */
    @GetMapping("/artifacts/category/{categoryId}")
    public ResponseEntity<List<ArtifactDTO>> getByCategory(
            @PathVariable Long categoryId) {
        List<ArtifactDTO> artifacts = artifactService.getArtifactsByCategory(categoryId);
        return ResponseEntity.ok(artifacts);
    }

    // ---- ADMIN ENDPOINTS ----

    /**
     * POST /admin/artifacts - Create new artifact
     */
    @PostMapping("/admin/artifacts")
    public ResponseEntity<ArtifactDTO> createArtifact(@RequestBody ArtifactDTO dto) {
        ArtifactDTO created = artifactService.createArtifact(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT /admin/artifacts/{id} - Update artifact
     */
    @PutMapping("/admin/artifacts/{id}")
    public ResponseEntity<ArtifactDTO> updateArtifact(
            @PathVariable Long id,
            @RequestBody ArtifactDTO dto) {
        ArtifactDTO updated = artifactService.updateArtifact(id, dto);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /admin/artifacts/{id} - Delete artifact
     */
    @DeleteMapping("/admin/artifacts/{id}")
    public ResponseEntity<String> deleteArtifact(@PathVariable Long id) {
        boolean deleted = artifactService.deleteArtifact(id);
        if (!deleted) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok("Artifact deleted successfully.");
    }
}
