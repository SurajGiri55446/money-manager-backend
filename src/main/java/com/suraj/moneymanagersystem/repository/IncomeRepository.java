package com.suraj.moneymanagersystem.repository;

import com.suraj.moneymanagersystem.entity.IncomeEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IncomeRepository extends JpaRepository<IncomeEntity, Long> {

    // Get all incomes for profile ordered by date DESC with category eagerly fetched
    @Query("SELECT i FROM IncomeEntity i JOIN FETCH i.category WHERE i.profile.id = :profileId ORDER BY i.date DESC")
    List<IncomeEntity> findByProfileIdWithCategory(@Param("profileId") Long profileId);

    // Get top 5 latest incomes with category eagerly fetched
    @Query("SELECT i FROM IncomeEntity i JOIN FETCH i.category WHERE i.profile.id = :profileId ORDER BY i.date DESC")
    List<IncomeEntity> findTop5ByProfileIdWithCategory(@Param("profileId") Long profileId, Pageable pageable);

    // Sum of all incomes for a given profile
    @Query("SELECT SUM(e.amount) FROM IncomeEntity e WHERE e.profile.id = :profileId")
    BigDecimal findTotalExpenseByProfileId(@Param("profileId") Long profileId);

    // Filtered by profileId, date range, keyword, with dynamic sorting
    List<IncomeEntity> findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(
            Long profileId,
            LocalDate startDate,
            LocalDate endDate,
            String keyword,
            org.springframework.data.domain.Sort sort
    );

    // Get all incomes between dates for a profile
    List<IncomeEntity> findByProfileIdAndDateBetween(
            Long profileId,
            LocalDate startDate,
            LocalDate endDate
    );
}
