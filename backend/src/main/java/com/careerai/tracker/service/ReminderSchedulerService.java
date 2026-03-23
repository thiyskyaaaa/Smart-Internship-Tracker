package com.careerai.tracker.service;

import com.careerai.tracker.model.ApplicationStage;
import com.careerai.tracker.model.InternshipApplication;
import com.careerai.tracker.repository.InternshipApplicationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
public class ReminderSchedulerService {

    private static final Logger log = LoggerFactory.getLogger(ReminderSchedulerService.class);

    private final InternshipApplicationRepository applicationRepository;
    private final EmailService emailService;

    public ReminderSchedulerService(InternshipApplicationRepository applicationRepository,
                                    EmailService emailService) {
        this.applicationRepository = applicationRepository;
        this.emailService = emailService;
    }

    @Scheduled(cron = "${app.reminders.cron:0 0 9 * * *}", zone = "UTC")
    @Transactional
    public void sendUpcomingDeadlineReminders() {
        Instant now = Instant.now();
        Instant upper = now.plus(Duration.ofHours(24));
        Instant nowMinusOneDay = now.minus(Duration.ofDays(1));

        List<InternshipApplication> due = applicationRepository.findDueForReminders(
                now,
                upper,
                ApplicationStage.OFFER_REJECTED,
                nowMinusOneDay
        );

        if (due.isEmpty()) {
            return;
        }

        log.info("Found {} applications due for reminders (now={}, upper={})", due.size(), now, upper);

        for (InternshipApplication app : due) {
            try {
                String toEmail = app.getUser().getEmail();
                if (toEmail == null || toEmail.isBlank()) {
                    continue;
                }
                emailService.sendDeadlineReminder(toEmail, app.getCompanyName(), app.getDeadline());
                app.setLastRemindedAt(Instant.now());
                applicationRepository.save(app);
            } catch (Exception ex) {
                // Keep scheduler resilient: a single email failure should not stop others.
                log.error("Failed to send reminder for application {}: {}", app.getId(), ex.getMessage(), ex);
            }
        }
    }
}

