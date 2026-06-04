package com.libraryms.service;

import com.libraryms.models.LibraryUser;
import com.libraryms.models.Loan;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;
    private final boolean enabled;
    private final String fromAddress;
    private final String verificationLinkBase;

    public EmailService(JavaMailSender mailSender,
                        @Value("${app.mail.enabled:false}") boolean enabled,
                        @Value("${app.mail.from:no-reply@libraryms.local}") String fromAddress,
                        @Value("${app.mail.verification-link-base:http://localhost:8080/swagger-ui.html}") String verificationLinkBase) {
        this.mailSender = mailSender;
        this.enabled = enabled;
        this.fromAddress = fromAddress;
        this.verificationLinkBase = verificationLinkBase;
    }

    public boolean sendVerificationOtp(LibraryUser user, String otp) {
        String subject = "Library MS account verification";
        String body = """
                Hello %s,

                Your verification code is: %s

                This code expires soon. After verification you can log in and receive your JWT access and refresh tokens.

                Swagger docs: %s
        """.formatted(user.getFullName(), otp, verificationLinkBase);
        return send(user.getEmail(), subject, body);
    }

    public boolean sendPasswordResetOtp(LibraryUser user, String otp) {
        String subject = "Library MS password reset";
        String body = """
                Hello %s,

                Your password reset code is: %s

                If you did not request this, you can ignore this email.
                """.formatted(user.getFullName(), otp);
        return send(user.getEmail(), subject, body);
    }

    public boolean sendBorrowConfirmation(LibraryUser user, Loan loan) {
        String subject = "Book borrowed successfully";
        String body = """
                Hello %s,

                You borrowed "%s".
                Borrowed at: %s
                Due date: %s

                Please return it on time to avoid late penalties.
        """.formatted(user.getFullName(), loan.getBook().getTitle(), loan.getBorrowedAt(), loan.getDueAt());
        return send(user.getEmail(), subject, body);
    }

    public boolean sendAccountActivated(LibraryUser user) {
        String subject = "Account activated";
        String body = """
                Hello %s,

                Your LibraryMS account is now active.
                You can log in and start borrowing books.
                """.formatted(user.getFullName());
        return send(user.getEmail(), subject, body);
    }

    public boolean sendDueSoonReminder(LibraryUser user, Loan loan) {
        String subject = "Library return reminder";
        String body = """
                Hello %s,

                The book "%s" is due on %s.

                Please return it before the due date.
                """.formatted(user.getFullName(), loan.getBook().getTitle(), loan.getDueAt());
        return send(user.getEmail(), subject, body);
    }

    private boolean send(String to, String subject, String body) {
        if (!enabled) {
            log.info("Mail disabled, skipping email to {} with subject '{}'", to, subject);
            return false;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(to);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
        return true;
    }
}
