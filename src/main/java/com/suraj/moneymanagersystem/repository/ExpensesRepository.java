package com.suraj.moneymanagersystem.repository;

import com.suraj.moneymanagersystem.entity.ExpenseEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ExpensesRepository extends JpaRepository<ExpenseEntity, Long> {

    // Get all expenses for profile with category eagerly fetched
    @Query("SELECT e FROM ExpenseEntity e JOIN FETCH e.category WHERE e.profile.id = :profileId ORDER BY e.date DESC")
    List<ExpenseEntity> findByProfileIdWithCategory(@Param("profileId") Long profileId);

    // Get latest 5 expenses with category
    @Query("SELECT e FROM ExpenseEntity e JOIN FETCH e.category WHERE e.profile.id = :profileId ORDER BY e.date DESC")
    List<ExpenseEntity> findTop5ByProfileIdOrderByDateDesc(@Param("profileId") Long profileId, Pageable pageable);

    // Sum of all expenses for a profile
    @Query("SELECT SUM(e.amount) FROM ExpenseEntity e WHERE e.profile.id = :profileId")
    BigDecimal findTotalExpenseByProfileId(@Param("profileId") Long profileId);

    // Filter by date range, keyword, and sorting
    List<ExpenseEntity> findByProfileIdAndDateBetweenAndNameContainingIgnoreCase(
            Long profileId,
            LocalDate startDate,
            LocalDate endDate,
            String keyword,
            Sort sort
    );

    // Expenses in a date range
    List<ExpenseEntity> findByProfileIdAndDateBetween(
            Long profileId,
            LocalDate startDate,
            LocalDate endDate
    );

    // Expenses on a specific date
    List<ExpenseEntity> findByProfileIdAndDate(Long profileId, LocalDate date);
}
