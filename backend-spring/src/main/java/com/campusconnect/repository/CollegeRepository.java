package com.campusconnect.repository;

import com.campusconnect.model.College;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CollegeRepository extends JpaRepository<College, Long> {

    Optional<College> findByCode(String code);

    boolean existsByCode(String code);

    List<College> findByIsActiveTrue();

    // Paginated version for SuperAdmin listing
    Page<College> findByIsActiveTrue(Pageable pageable);

    long countByIsActiveTrue();

    List<College> findByNameContainingIgnoreCaseOrCodeContainingIgnoreCase(String name, String code);

    default boolean existsByCollegeCode(String code) {
        return existsByCode(code);
    }
}
