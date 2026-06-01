package com.magic.backend.notification.scheduler;

import com.magic.backend.notification.entity.NotificationType;
import com.magic.backend.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReminderEngine {

    private final NotificationService notificationService;

    /**
     * Runs daily at midnight UTC to check for anniversaries, birthdays,
     * and relationship milestones.
     */
    @Scheduled(cron = "0 0 0 * * ?")
    @SchedulerLock(name = "dailyRemindersTask", lockAtMostFor = "1h", lockAtLeastFor = "5m")
    public void processDailyReminders() {
        log.info("Starting daily reminders processing...");

        try {
            // TODO: Query TimelineEvents for today's anniversaries
            // TODO: Query UserProfiles for today's birthdays
            // TODO: Generate system notifications using NotificationService
            
            log.info("Successfully completed daily reminders processing.");
        } catch (Exception e) {
            log.error("Error processing daily reminders", e);
        }
    }
}
