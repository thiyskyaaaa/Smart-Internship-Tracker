package com.careerai.tracker.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

@Service
public class EmailService {

    private final JavaMailSender mailSender;
    private final String fromAddress;

    public EmailService(JavaMailSender mailSender, @Value("${GMAIL_FROM_ADDRESS:}") String fromAddress) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress == null || fromAddress.isBlank() ? null : fromAddress;
    }

    public void sendDeadlineReminder(String toEmail, String companyName, Instant deadline) {
        String formattedDeadline = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'")
                .withZone(ZoneOffset.UTC)
                .format(deadline);

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        if (fromAddress != null) {
            message.setFrom(fromAddress);
        }
        message.setSubject("CareerAI: Follow up deadline for " + companyName);
        message.setText("""
                Hi there,

                This is a reminder that your follow-up deadline is coming up:
                Company: %s
                Deadline: %s

                Good luck!
                CareerAI Smart Internship Tracker
                """.formatted(companyName, formattedDeadline));

        try {
            mailSender.send(message);
        } catch (MailException ex) {
            // Intentionally rethrow to let the scheduler log a failure.
            throw ex;
        }
    }
}

