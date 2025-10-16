package com.suraj.moneymanagersystem.repository;

import com.suraj.moneymanagersystem.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    // Fetch all categories for a user
    List<CategoryEntity> findByProfileId(Long profileId);

    // Fetch a category by ID and user ID
    Optional<CategoryEntity> findByIdAndProfileId(Long id, Long profileId);

    // Fetch categories by type and user ID (e.g. "INCOME" or "EXPENSE")
    List<CategoryEntity> findByTypeAndProfileId(String type, Long profileId);

    // Check if a category name already exists for a user
    boolean existsByNameAndProfileId(String name, Long profileId);
}
