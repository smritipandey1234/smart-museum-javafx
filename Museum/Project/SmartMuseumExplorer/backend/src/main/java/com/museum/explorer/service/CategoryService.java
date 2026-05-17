package com.museum.explorer.service;

import com.museum.explorer.entity.Category;
import com.museum.explorer.entity.Dynasty;
import com.museum.explorer.entity.Region;
import com.museum.explorer.repository.CategoryRepository;
import com.museum.explorer.repository.DynastyRepository;
import com.museum.explorer.repository.RegionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for Categories, Dynasties, and Regions.
 * Provides lookup data for dropdowns in frontend.
 */
@Service
public class CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private DynastyRepository dynastyRepository;

    @Autowired
    private RegionRepository regionRepository;

    // Get all categories
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // Get all dynasties
    public List<Dynasty> getAllDynasties() {
        return dynastyRepository.findAll();
    }

    // Get all regions
    public List<Region> getAllRegions() {
        return regionRepository.findAll();
    }

    // Add new category
    public Category createCategory(Category category) {
        return categoryRepository.save(category);
    }

    // Add new dynasty
    public Dynasty createDynasty(Dynasty dynasty) {
        return dynastyRepository.save(dynasty);
    }

    // Add new region
    public Region createRegion(Region region) {
        return regionRepository.save(region);
    }
}
