package com.museum.explorer.service;

import com.museum.explorer.dto.ArtifactDTO;
import com.museum.explorer.entity.Artifact;
import com.museum.explorer.entity.Category;
import com.museum.explorer.entity.Dynasty;
import com.museum.explorer.entity.Region;
import com.museum.explorer.repository.ArtifactRepository;
import com.museum.explorer.repository.CategoryRepository;
import com.museum.explorer.repository.DynastyRepository;
import com.museum.explorer.repository.RegionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service layer for Artifact operations.
 * Contains business logic between Controller and Repository.
 */
@Service
public class ArtifactService {

    @Autowired
    private ArtifactRepository artifactRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private DynastyRepository dynastyRepository;

    @Autowired
    private RegionRepository regionRepository;

    // ---- GET ALL ARTIFACTS ----
    public List<ArtifactDTO> getAllArtifacts() {
        return artifactRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // ---- GET ARTIFACT BY ID ----
    public ArtifactDTO getArtifactById(Long id) {
        Optional<Artifact> artifact = artifactRepository.findById(id);
        return artifact.map(this::convertToDTO).orElse(null);
    }

    // ---- SEARCH ARTIFACTS BY KEYWORD ----
    public List<ArtifactDTO> searchArtifacts(String keyword) {
        return artifactRepository.searchByKeyword(keyword)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // ---- FILTER BY CATEGORY ----
    public List<ArtifactDTO> getArtifactsByCategory(Long categoryId) {
        return artifactRepository.findByCategoryId(categoryId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // ---- CREATE NEW ARTIFACT (Admin) ----
    public ArtifactDTO createArtifact(ArtifactDTO dto) {
        Artifact artifact = convertToEntity(dto);
        Artifact saved = artifactRepository.save(artifact);
        return convertToDTO(saved);
    }

    // ---- UPDATE ARTIFACT (Admin) ----
    public ArtifactDTO updateArtifact(Long id, ArtifactDTO dto) {
        Optional<Artifact> existing = artifactRepository.findById(id);
        if (existing.isEmpty()) return null;

        Artifact artifact = existing.get();
        artifact.setName(dto.getName());
        artifact.setMaterial(dto.getMaterial());
        artifact.setPeriod(dto.getPeriod());
        artifact.setCentury(dto.getCentury());
        artifact.setMuseumName(dto.getMuseumName());
        artifact.setDeityOrMotif(dto.getDeityOrMotif());
        artifact.setDescription(dto.getDescription());
        artifact.setImagePath(dto.getImagePath());
        // CHANGED: Prefer explicit imageUrl; fallback to existing imagePath.
        artifact.setImageUrl(dto.getImageUrl());
        artifact.setSourceUrl(dto.getSourceUrl());

        // Update foreign keys
        if (dto.getCategoryId() != null) {
            categoryRepository.findById(dto.getCategoryId())
                    .ifPresent(artifact::setCategory);
        }
        if (dto.getDynastyId() != null) {
            dynastyRepository.findById(dto.getDynastyId())
                    .ifPresent(artifact::setDynasty);
        }
        if (dto.getRegionId() != null) {
            regionRepository.findById(dto.getRegionId())
                    .ifPresent(artifact::setRegion);
        }

        Artifact updated = artifactRepository.save(artifact);
        return convertToDTO(updated);
    }

    // ---- DELETE ARTIFACT (Admin) ----
    public boolean deleteArtifact(Long id) {
        if (artifactRepository.existsById(id)) {
            artifactRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // ---- CONVERT Entity -> DTO ----
    private ArtifactDTO convertToDTO(Artifact artifact) {
        ArtifactDTO dto = new ArtifactDTO();
        dto.setId(artifact.getId());
        dto.setArtifactCode(artifact.getArtifactCode());
        dto.setName(artifact.getName());
        dto.setMaterial(artifact.getMaterial());
        dto.setPeriod(artifact.getPeriod());
        dto.setCentury(artifact.getCentury());
        dto.setMuseumName(artifact.getMuseumName());
        dto.setDeityOrMotif(artifact.getDeityOrMotif());
        dto.setDescription(artifact.getDescription());
        dto.setImagePath(artifact.getImagePath());
        // CHANGED: Keep API stable by always exposing imageUrl if available.
        if (artifact.getImageUrl() != null && !artifact.getImageUrl().isBlank()) {
            dto.setImageUrl(artifact.getImageUrl());
        } else {
            dto.setImageUrl(artifact.getImagePath());
        }
        dto.setSourceUrl(artifact.getSourceUrl());

        // Map related entities
        if (artifact.getCategory() != null) {
            dto.setCategoryId(artifact.getCategory().getId());
            dto.setCategoryName(artifact.getCategory().getName());
        }
        if (artifact.getDynasty() != null) {
            dto.setDynastyId(artifact.getDynasty().getId());
            dto.setDynastyName(artifact.getDynasty().getName());
        }
        if (artifact.getRegion() != null) {
            dto.setRegionId(artifact.getRegion().getId());
            dto.setRegionName(artifact.getRegion().getName());
        }
        return dto;
    }

    // ---- CONVERT DTO -> Entity ----
    private Artifact convertToEntity(ArtifactDTO dto) {
        Artifact artifact = new Artifact();
        artifact.setArtifactCode(dto.getArtifactCode());
        artifact.setName(dto.getName());
        artifact.setMaterial(dto.getMaterial());
        artifact.setPeriod(dto.getPeriod());
        artifact.setCentury(dto.getCentury());
        artifact.setMuseumName(dto.getMuseumName());
        artifact.setDeityOrMotif(dto.getDeityOrMotif());
        artifact.setDescription(dto.getDescription());
        artifact.setImagePath(dto.getImagePath());
        artifact.setImageUrl(dto.getImageUrl());
        artifact.setSourceUrl(dto.getSourceUrl());

        // Fetch related entities by ID
        if (dto.getCategoryId() != null) {
            categoryRepository.findById(dto.getCategoryId())
                    .ifPresent(artifact::setCategory);
        }
        if (dto.getDynastyId() != null) {
            dynastyRepository.findById(dto.getDynastyId())
                    .ifPresent(artifact::setDynasty);
        }
        if (dto.getRegionId() != null) {
            regionRepository.findById(dto.getRegionId())
                    .ifPresent(artifact::setRegion);
        }
        return artifact;
    }
}
