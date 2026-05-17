package com.museum.explorer.repository;

import com.museum.explorer.entity.Artifact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for Artifact entity.
 * Spring Data JPA auto-implements CRUD operations.
 */
@Repository
public interface ArtifactRepository extends JpaRepository<Artifact, Long> {

    // Search artifacts by name (case-insensitive)
    List<Artifact> findByNameContainingIgnoreCase(String name);

    // Filter by category ID
    List<Artifact> findByCategoryId(Long categoryId);

    // Filter by dynasty ID
    List<Artifact> findByDynastyId(Long dynastyId);

    // Filter by region ID
    List<Artifact> findByRegionId(Long regionId);

    // Filter by material
    List<Artifact> findByMaterialContainingIgnoreCase(String material);

    // Custom query: search across multiple fields
    @Query("SELECT a FROM Artifact a WHERE " +
           "LOWER(a.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.material) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.period) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(a.deityOrMotif) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Artifact> searchByKeyword(@Param("keyword") String keyword);

    // Find by artifact code
    Artifact findByArtifactCode(String artifactCode);
}
