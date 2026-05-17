package com.museum.explorer.entity;

import jakarta.persistence.*;
import java.util.List;

/**
 * Entity representing a historical dynasty.
 * Examples: Gupta Dynasty, Chola Dynasty, Maurya Dynasty
 */
@Entity
@Table(name = "dynasties")
public class Dynasty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "start_year")
    private Integer startYear;  // Negative = BCE

    @Column(name = "end_year")
    private Integer endYear;    // Negative = BCE

    // One dynasty has many artifacts
    @OneToMany(mappedBy = "dynasty", fetch = FetchType.LAZY)
    private List<Artifact> artifacts;

    // Constructors
    public Dynasty() {}

    public Dynasty(String name, Integer startYear, Integer endYear) {
        this.name = name;
        this.startYear = startYear;
        this.endYear = endYear;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getStartYear() { return startYear; }
    public void setStartYear(Integer startYear) { this.startYear = startYear; }

    public Integer getEndYear() { return endYear; }
    public void setEndYear(Integer endYear) { this.endYear = endYear; }

    public List<Artifact> getArtifacts() { return artifacts; }
    public void setArtifacts(List<Artifact> artifacts) { this.artifacts = artifacts; }

    @Override
    public String toString() {
        return "Dynasty{id=" + id + ", name='" + name + "', " + startYear + " to " + endYear + "}";
    }
}
