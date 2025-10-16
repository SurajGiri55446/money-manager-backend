package com.suraj.moneymanagersystem.controller;

import com.suraj.moneymanagersystem.entity.ProfileEntity;
import com.suraj.moneymanagersystem.service.*;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

@RestController
@RequestMapping("/api/v1.0/email")
@RequiredArgsConstructor
public class EmailController {

    private  final ExcelService excelService;
     private final IncomeService incomeService;
     private final ExpenseService expenseService;
     private final EmailService emailService;
     private final ProfileService profileService;

     //add methods to handle email-related requests here
     @GetMapping("/income-excel")
     public ResponseEntity<Void> emailIncomeExcel() throws IOException, MessagingException {
         ProfileEntity profile = profileService.getCurrentProfile();

         // Prepare Excel as byte array
         ByteArrayOutputStream baos = new ByteArrayOutputStream();
         excelService.writeIncomesToExcel(baos, incomeService.getCurrentMonthIncomeForCurrentUser());

         // Send email with attachment
         emailService.sendEmailWithAttachment(
                 profile.getEmail(),
                 "Your Income Excel Report",
                 "Please find attached your income report.",
                 baos.toByteArray(),
                 "income.xlsx"
         );

         return ResponseEntity.ok().build();
     }

    @GetMapping("/expense-excel")
    public ResponseEntity<Void> emailExpenseExcel() throws IOException, MessagingException {
        ProfileEntity profile = profileService.getCurrentProfile();

        // Prepare Excel as byte array
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        excelService.writeExpenseToExcel(baos, expenseService.getCurrentMonthExpensesForCurrentUser());

        // Send email with attachment
        emailService.sendEmailWithAttachment(
                profile.getEmail(),
                "Your Expense Excel Report",
                "Please find attached your Income report.",
                baos.toByteArray(),
                "expenses.xlsx"
        );

        return ResponseEntity.ok().build();
    }


}
