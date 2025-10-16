package com.suraj.moneymanagersystem.service;

import com.suraj.moneymanagersystem.dto.ExpenseDTO;
import com.suraj.moneymanagersystem.dto.IncomeDTO;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.stream.IntStream;

@Service
public class ExcelService {

    public void writeIncomesToExcel(OutputStream os, List<IncomeDTO> incomes) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Incomes");

            // Create header row
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("S.NO");
            header.createCell(1).setCellValue("Name");
            header.createCell(2).setCellValue("Category");
            header.createCell(3).setCellValue("Amount");
            header.createCell(4).setCellValue("Date");

            // Fill data rows
            IntStream.range(0, incomes.size()).forEach(i -> {
                IncomeDTO income = incomes.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(i + 1); // S.NO
                row.createCell(1).setCellValue(income.getName() != null ? income.getName() : "N/A");
                row.createCell(2).setCellValue(income.getCategoryName() != null ? income.getCategoryName() : "N/A");
                row.createCell(3).setCellValue(income.getAmount() != null ? income.getAmount().doubleValue() : 0.0);
                row.createCell(4).setCellValue(income.getDate() != null ? income.getDate().toString() : "N/A");
            });

            workbook.write(os);
        }
    }

    public void writeExpenseToExcel(OutputStream os, List<ExpenseDTO> expenses) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Expenses");

            // Create header row
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("S.NO");
            header.createCell(1).setCellValue("Name");
            header.createCell(2).setCellValue("Category");
            header.createCell(3).setCellValue("Amount");
            header.createCell(4).setCellValue("Date");

            // Fill data rows
            IntStream.range(0, expenses.size()).forEach(i -> {
                ExpenseDTO exp = expenses.get(i);
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(i + 1); // S.NO
                row.createCell(1).setCellValue(exp.getName() != null ? exp.getName() : "N/A");
                row.createCell(2).setCellValue(exp.getCategoryName() != null ? exp.getCategoryName() : "N/A");
                row.createCell(3).setCellValue(exp.getAmount() != null ? exp.getAmount().doubleValue() : 0.0);
                row.createCell(4).setCellValue(exp.getDate() != null ? exp.getDate().toString() : "N/A");
            });

            workbook.write(os);
        }
    }

}
