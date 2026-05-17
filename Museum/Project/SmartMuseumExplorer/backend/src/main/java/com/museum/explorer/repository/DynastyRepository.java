package com.museum.explorer.repository;

import com.museum.explorer.entity.Dynasty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for Dynasty entity.
 */
@Repository
public interface DynastyRepository extends JpaRepository<Dynasty, Long> {
    Dynasty findByName(String name);
}
