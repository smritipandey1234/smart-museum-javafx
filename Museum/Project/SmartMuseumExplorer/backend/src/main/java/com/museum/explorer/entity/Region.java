package com.museum.explorer.entity;

import jakarta.persistence.*;
import java.util.List;

/**
 * Entity representing a geographic region.
 * Examples: South India, North India, Gandhara, Bengal
 */
@Entity
@Table(name = "regions")
public class Region {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    // One region has many artifacts
    @OneToMany(mappedBy = "region", fetch = FetchType.LAZY)
    private List<Artifact> artifacts;

    // Constructors
    public Region() {}

    public Region(String name) {
        this.name = name;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<Artifact> getArtifacts() { return artifacts; }
    public void setArtifacts(List<Artifact> artifacts) { this.artifacts = artifacts; }

    @Override
    public String toString() {
        return "Region{id=" + id + ", name='" + name + "'}";
    }
}
