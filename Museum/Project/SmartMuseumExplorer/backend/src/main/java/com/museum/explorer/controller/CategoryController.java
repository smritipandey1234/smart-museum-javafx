package com.museum.explorer.controller;

import com.museum.explorer.entity.Category;
import com.museum.explorer.entity.Dynasty;
import com.museum.explorer.entity.Region;
import com.museum.explorer.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Category, Dynasty, and Region endpoints.
 * Used by frontend for dropdown menus and category browsing.
 */
@RestController
@CrossOrigin(origins = "*")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    // GET /categories - All categories
    @GetMapping("/categories")
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    // GET /dynasties - All dynasties
    @GetMapping("/dynasties")
    public ResponseEntity<List<Dynasty>> getAllDynasties() {
        return ResponseEntity.ok(categoryService.getAllDynasties());
    }

    // GET /regions - All regions
    @GetMapping("/regions")
    public ResponseEntity<List<Region>> getAllRegions() {
        return ResponseEntity.ok(categoryService.getAllRegions());
    }

    // POST /admin/categories - Add new category
    @PostMapping("/admin/categories")
    public ResponseEntity<Category> createCategory(@RequestBody Category category) {
        return ResponseEntity.ok(categoryService.createCategory(category));
    }

    // POST /admin/dynasties - Add new dynasty
    @PostMapping("/admin/dynasties")
    public ResponseEntity<Dynasty> createDynasty(@RequestBody Dynasty dynasty) {
        return ResponseEntity.ok(categoryService.createDynasty(dynasty));
    }

    // POST /admin/regions - Add new region
    @PostMapping("/admin/regions")
    public ResponseEntity<Region> createRegion(@RequestBody Region region) {
        return ResponseEntity.ok(categoryService.createRegion(region));
    }
}
