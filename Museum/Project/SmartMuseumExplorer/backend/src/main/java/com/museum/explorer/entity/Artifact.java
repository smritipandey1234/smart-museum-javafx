package com.museum.explorer.entity;

import jakarta.persistence.*;

/**
 * Core entity representing a museum artifact.
 * Contains all metadata about a historical artifact.
 * Foreign keys link to Category, Dynasty, and Region tables.
 */
@Entity
@Table(name = "artifacts")
public class Artifact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Unique artifact code e.g., ART001
    @Column(name = "artifact_code", unique = true, length = 20)
    private String artifactCode;

    // Artifact name
    @Column(nullable = false, length = 200)
    private String name;

    // Foreign key: Category
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;

    // Foreign key: Dynasty
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "dynasty_id")
    private Dynasty dynasty;

    // Foreign key: Region
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "region_id")
    private Region region;

    // Material (e.g., Bronze, Stone, Gold, Terracotta)
    @Column(length = 100)
    private String material;

    // Historical period (e.g., "300 CE - 500 CE")
    @Column(length = 100)
    private String period;

    // Century (e.g., "4th Century CE")
    @Column(length = 50)
    private String century;

    // Museum where original is housed
    @Column(name = "museum_name", length = 200)
    private String museumName;

    // Deity or main motif depicted
    @Column(name = "deity_or_motif", length = 100)
    private String deityOrMotif;

    // Detailed description
    @Column(columnDefinition = "TEXT")
    private String description;

    // Local image path (e.g., images/artifacts/art001.png)
    @Column(name = "image_path", length = 300)
    private String imagePath;

    // CHANGED: Optional image URL support for frontend rendering.
    @Column(name = "image_url", length = 500)
    private String imageUrl;

    // Source URL for reference
    @Column(name = "source_url", length = 500)
    private String sourceUrl;

    // Constructors
    public Artifact() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getArtifactCode() { return artifactCode; }
    public void setArtifactCode(String artifactCode) { this.artifactCode = artifactCode; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }

    public Dynasty getDynasty() { return dynasty; }
    public void setDynasty(Dynasty dynasty) { this.dynasty = dynasty; }

    public Region getRegion() { return region; }
    public void setRegion(Region region) { this.region = region; }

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

    @Override
    public String toString() {
        return "Artifact{id=" + id + ", code='" + artifactCode + "', name='" + name + "'}";
    }
}
