package com.suraj.moneymanagersystem.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FilterDTO {
    private String type;
    private String startDate;  // Change from LocalDate to String
    private String endDate;    // Change from LocalDate to String
    private String keyword;
    private String sortField;
    private String sortOrder;
}