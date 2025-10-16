package com.suraj.moneymanagersystem.controller;

import com.suraj.moneymanagersystem.dto.ExpenseDTO;
import com.suraj.moneymanagersystem.dto.FilterDTO;
import com.suraj.moneymanagersystem.dto.IncomeDTO;
import com.suraj.moneymanagersystem.service.ExpenseService;
import com.suraj.moneymanagersystem.service.IncomeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/filter")
public class FilterController {

    private final ExpenseService expenseService;
    private final IncomeService incomeService;

    @PostMapping
    public ResponseEntity<?> filterTransactions(@RequestBody FilterDTO filterDTO) {
        try {
            // ✅ STEP 2.1: Parse dates from String to LocalDate
            LocalDate startDate = parseStartDate(filterDTO.getStartDate());
            LocalDate endDate = parseEndDate(filterDTO.getEndDate());

            // ✅ STEP 2.2: Validate date range
            if (startDate.isAfter(endDate)) {
                return ResponseEntity.badRequest().body("Start date cannot be after end date");
            }

            // ✅ STEP 2.3: Set default values for other fields
            String keyword = filterDTO.getKeyword() != null ? filterDTO.getKeyword() : "";
            String sortField = filterDTO.getSortField() != null ? filterDTO.getSortField() : "date";

            Sort.Direction direction = "desc".equalsIgnoreCase(filterDTO.getSortOrder())
                    ? Sort.Direction.DESC
                    : Sort.Direction.ASC;

            Sort sort = Sort.by(direction, sortField);

            // ✅ STEP 2.4: Filter based on type
            if ("income".equalsIgnoreCase(filterDTO.getType())) {
                List<IncomeDTO> incomes = incomeService.filterIncome(startDate, endDate, keyword, sort);
                return ResponseEntity.ok(incomes);
            } else if ("expense".equalsIgnoreCase(filterDTO.getType())) {
                List<ExpenseDTO> expenses = expenseService.filterExpenses(startDate, endDate, keyword, sort);
                return ResponseEntity.ok(expenses);
            } else {
                return ResponseEntity.badRequest().body("Invalid type. Must be 'income' or 'expense'.");
            }

        } catch (DateTimeParseException e) {
            // ✅ STEP 2.5: Handle date parsing errors
            return ResponseEntity.badRequest().body("Invalid date format. Please use YYYY-MM-DD format.");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("An error occurred while filtering transactions: " + e.getMessage());
        }
    }

    // ✅ STEP 2.6: Helper method to parse start date
    private LocalDate parseStartDate(String startDateStr) {
        if (startDateStr == null || startDateStr.trim().isEmpty()) {
            // Default to 1 year ago if no start date provided
            return LocalDate.now().minusYears(1);
        }
        // Parse the string to LocalDate (expects "YYYY-MM-DD" format)
        return LocalDate.parse(startDateStr);
    }

    // ✅ STEP 2.7: Helper method to parse end date
    private LocalDate parseEndDate(String endDateStr) {
        if (endDateStr == null || endDateStr.trim().isEmpty()) {
            // Default to today if no end date provided
            return LocalDate.now();
        }
        // Parse the string to LocalDate (expects "YYYY-MM-DD" format)
        return LocalDate.parse(endDateStr);
    }
}