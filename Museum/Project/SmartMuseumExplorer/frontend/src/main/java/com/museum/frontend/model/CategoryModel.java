package com.museum.frontend.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Model for Category, Dynasty, and Region objects from API.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CategoryModel {
    private Long id;
    private String name;
    private Integer startYear;
    private Integer endYear;

    public CategoryModel() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getStartYear() { return startYear; }
    public void setStartYear(Integer startYear) { this.startYear = startYear; }

    public Integer getEndYear() { return endYear; }
    public void setEndYear(Integer endYear) { this.endYear = endYear; }

    // Used for ComboBox display
    @Override
    public String toString() { return name != null ? name : ""; }
}
