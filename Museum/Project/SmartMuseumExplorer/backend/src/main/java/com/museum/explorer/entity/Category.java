package com.museum.explorer.entity;

import jakarta.persistence.*;
import java.util.List;

/**
 * Entity representing an artifact category.
 * Examples: Sculptures, Coins, Inscriptions, Ritual Objects
 */
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    // One category has many artifacts
    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<Artifact> artifacts;

    // Constructors
    public Category() {}

    public Category(String name) {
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
        return "Category{id=" + id + ", name='" + name + "'}";
    }
}
