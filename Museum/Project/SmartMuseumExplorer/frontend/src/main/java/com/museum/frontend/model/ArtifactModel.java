package com.museum.frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Model class matching the ArtifactDTO from backend.
 * Used to deserialize JSON responses from the REST API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ArtifactModel {

    private Long id;
    private String artifactCode;
    private String name;
    private String categoryName;
    private Long categoryId;
    private String dynastyName;
    private Long dynastyId;
    private String regionName;
    private Long regionId;
    private String material;
    private String period;
    private String century;
    private String museumName;
    private String deityOrMotif;
    private String description;
    private String imagePath;
    // CHANGED: Added imageUrl support while keeping imagePath.
    private String imageUrl;
    private String sourceUrl;

    public ArtifactModel() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getArtifactCode() { return artifactCode; }
    public void setArtifactCode(String artifactCode) { this.artifactCode = artifactCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public String getDynastyName() { return dynastyName; }
    public void setDynastyName(String dynastyName) { this.dynastyName = dynastyName; }

    public Long getDynastyId() { return dynastyId; }
    public void setDynastyId(Long dynastyId) { this.dynastyId = dynastyId; }

    public String getRegionName() { return regionName; }
    public void setRegionName(String regionName) { this.regionName = regionName; }

    public Long getRegionId() { return regionId; }
    public void setRegionId(Long regionId) { this.regionId = regionId; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }

    public String getCentury() { return century; }
    public void setCentury(String century) { this.century = century; }

    public String getMuseumName() { return museumName; }
    public void setMuseumName(String museumName) { this.museumName = museumName; }

    public String getDeityOrMotif() { return deityOrMotif; }
    public void setDeityOrMotif(String deityOrMotif) { this.deityOrMotif = deityOrMotif; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getSourceUrl() { return sourceUrl; }
    public void setSourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; }

    // CHANGED: Use imageUrl first, then fallback to legacy imagePath.
    public String getResolvedImageUrl() {
        if (imageUrl != null && !imageUrl.isBlank()) {
            return imageUrl;
        }
        return imagePath;
    }

    @Override
    public String toString() {
        return name + " (" + artifactCode + ")";
    }
}
