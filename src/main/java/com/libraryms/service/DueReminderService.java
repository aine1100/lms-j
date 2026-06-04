package com.libraryms.service;

import com.libraryms.enums.NotificationType;
import com.libraryms.models.Loan;
import com.libraryms.repository.LoanRepository;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DueReminderService {

    private final LoanRepository loanRepository;
    private final EmailService emailService;
    private final NotificationService notificationService;
    private final int reminderDaysBeforeDue;

    public DueReminderService(LoanRepository loanRepository,
                              EmailService emailService,
                              NotificationService notificationService,
                              @Value("${app.loan.reminder-days-before-due:3}") int reminderDaysBeforeDue) {
        this.loanRepository = loanRepository;
        this.emailService = emailService;
        this.notificationService = notificationService;
        this.reminderDaysBeforeDue = reminderDaysBeforeDue;
    }

    @Scheduled(cron = "${library.reminders.cron:0 0 8 * * *}", zone = "${library.reminders.zone:Africa/Johannesburg}")
    @Transactional
    public void sendUpcomingDueDateAlerts() {
        LocalDate targetDate = LocalDate.now().plusDays(reminderDaysBeforeDue);
        List<Loan> loans = loanRepository.findAll().stream()
                .filter(loan -> loan.getStatus().name().equals("BORROWED"))
                .filter(loan -> loan.getDueAt().equals(targetDate))
                .filter(loan -> loan.getDueReminderSentAt() == null)
                .toList();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM uuuu");
        for (Loan loan : loans) {
            String message = "Your borrowed book '" + loan.getBook().getTitle() + "' is due on "
                    + loan.getDueAt().format(formatter) + ". Please return it on time.";
            emailService.sendDueSoonReminder(loan.getBorrower(), loan);
            notificationService.create(
                    loan.getBorrower(),
                    "Book return reminder",
                    message,
                    NotificationType.LOAN_REMINDER
            );
            loan.markDueReminderSent();
            loanRepository.save(loan);
        }
    }
}
