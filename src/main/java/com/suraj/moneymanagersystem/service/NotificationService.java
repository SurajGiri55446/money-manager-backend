package com.suraj.moneymanagersystem.service;

import com.suraj.moneymanagersystem.dto.ExpenseDTO;
import com.suraj.moneymanagersystem.entity.ProfileEntity;
import com.suraj.moneymanagersystem.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final ProfileRepository profileRepository;
    private final EmailService emailService;
    private final ExpenseService expenseService;

    @Value("${money.manager.frontend.url}")
    private String frontendUrl;

    @Scheduled(cron = "0 0 0 22 * *", zone = "Asia/Kolkata")
    public void sendDailyIncomeExpenseReminder() {
        log.info("Job started: sendDailyIncomeExpenseReminder()");
        List<ProfileEntity> profiles = profileRepository.findAll();
        for (ProfileEntity profile : profiles) {
            String body = "Hi " + profile.getFullName() + ",<br><br>" +
                    "This is a friendly reminder to add your income and expenses for today in Money Manager.<br><br>" +
                    "<a href=\"" + frontendUrl + "\" style='display:inline-block;padding:10px 20px;background-color:#4CAF50;color:#fff;text-decoration:none;border-radius:5px;font-weight:bold;'>Go to Money Manager</a><br><br>" +
                    "Best regards,<br>Money Manager Team";
            emailService.sendEmail(profile.getEmail(), "Daily Reminder: Add Your Income and Expenses", body);
        }
        log.info("Job completed: sendDailyIncomeExpenseReminder()");
    }

    @Scheduled(cron = "0 0 0 21 * *", zone = "Asia/Kolkata")
    public void sendDailyExpenseSummary() {
        log.info("Job started: sendDailyExpenseSummary()");
        List<ProfileEntity> profiles = profileRepository.findAll();

        for (ProfileEntity profile : profiles) {
            List<ExpenseDTO> todayExpenses = expenseService.getExpensesForUserOnDate(profile.getId(),LocalDate.now());
            if (!todayExpenses.isEmpty()) {
                StringBuilder table = new StringBuilder();
                table.append("<table style='border-collapse:collapse;width:100%;'>");
                table.append("<tr style='background-color:#f2f2f2;'>")
                        .append("<th style='border:1px solid #ddd;padding:8px;'>No</th>")
                        .append("<th style='border:1px solid #ddd;padding:8px;'>Name</th>")
                        .append("<th style='border:1px solid #ddd;padding:8px;'>Amount</th>")
                        .append("<th style='border:1px solid #ddd;padding:8px;'>Category</th>")
                        .append("<th style='border:1px solid #ddd;padding:8px;'>Date</th>")
                        .append("</tr>");

                int i = 1;
                for (ExpenseDTO expenseDTO : todayExpenses) {
                    table.append("<tr>")
                            .append("<td style='border:1px solid #ddd;padding:8px;'>").append(i++).append("</td>")
                            .append("<td style='border:1px solid #ddd;padding:8px;'>").append(expenseDTO.getName()).append("</td>")
                            .append("<td style='border:1px solid #ddd;padding:8px;'>").append(expenseDTO.getAmount()).append("</td>")
                            .append("<td style='border:1px solid #ddd;padding:8px;'>").append(expenseDTO.getCategoryName() != null ? expenseDTO.getCategoryName() : "N/A").append("</td>")
                            .append("<td style='border:1px solid #ddd;padding:8px;'>").append(expenseDTO.getDate()).append("</td>")
                            .append("</tr>");
                }
                table.append("</table>");

                String body = "Hi " + profile.getFullName() + ",<br><br>" +
                        "Here is a summary of your expenses for today:<br><br>" +
                        table + "<br><br>" +
                        "Best regards,<br>Money Manager Team";

                emailService.sendEmail(profile.getEmail(), "Your Daily Expense Summary", body);
            }
        }

        log.info("Job completed: sendDailyExpenseSummary()");
    }
}
