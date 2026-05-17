package com.museum.explorer.repository;

import com.museum.explorer.entity.Region;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Region entity.
 */
@Repository
public interface RegionRepository extends JpaRepository<Region, Long> {
    Region findByName(String name);
}
