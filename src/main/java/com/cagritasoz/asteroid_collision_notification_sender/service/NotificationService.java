package com.cagritasoz.asteroid_collision_notification_sender.service;

import com.cagritasoz.asteroid_alert_event.AsteroidCollisionEvent;
import com.cagritasoz.asteroid_collision_notification_sender.repository.NotificationRepository;
import com.cagritasoz.asteroid_collision_notification_sender.repository.UserRepository;
import com.cagritasoz.asteroid_collision_notification_sender.service.entity.Notification;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    private final UserRepository userRepository;

    private final EmailService emailService;

    private static final String ASTEROID_ALERT = "asteroid-alert";

    @KafkaListener(topics = ASTEROID_ALERT, groupId = "asteroid-notification-sender")
    public void processAsteroidCollisionEvent(AsteroidCollisionEvent event) {
        log.info("Received asteroid collision event: {}", event);

        final Notification notification = Notification.builder()
                .asteroidId(event.getAsteroidId())
                .asteroidName(event.getAsteroidName())
                .estimatedDiameterAvgMeters(event.getEstimatedDiameterAvgMeters())
                .closeApproachDate(LocalDate.parse(event.getCloseApproachDate()))
                .kilometersPerSecond(event.getKilometersPerSecond())
                .missDistanceKilometers(new BigDecimal(String.valueOf(event.getMissDistanceKilometers())))
                .emailSent(false) // New notification came, email not yet sent!
                .build();

        /*
        Even though method is not annotated with @Transactional, this still works because:
👉      Spring Data JPA repository methods are transactional by default.
         */

        final Notification savedNotification = notificationRepository.saveAndFlush(notification); // id populated.
        log.info("Notification saved: {}", savedNotification);
    }

    //Runs in its own thread.
    @Scheduled(fixedDelay = 20_000) // Wait for other tick to finish first then after 20 seconds, run tick
    @Transactional
    public void sendAsteroidCollisionEmail() {
        log.info("Triggering scheduled job to send emails");
        List<Notification> notificationList = notificationRepository.findByEmailSent(false); //Query the database

        if(notificationList.isEmpty()) {
            log.info("No pending notifications found at: {} ", LocalDateTime.now());
            return;
        }

        log.info("Found {} pending notifications", notificationList.size());

        List<String> toEmails = userRepository.findAllEmailsAndNotificationEnabled();

        if(toEmails.isEmpty()) {
            log.info("Found no users to send emails to");
            return;
        }

        log.info("Found {} users to send emails to", toEmails.size());

        // If something goes wrong when sending the emails, these asteroid notifications are lost.
        // We assume that they are sent successfully for simplicity.
        // This is not how it is done in real systems!!
        notificationList.forEach(notification -> notification.setEmailSent(true));

        notificationRepository.saveAll(notificationList);

        String emailText = emailService.createEmailText(notificationList);

        toEmails.forEach(email -> {
            emailService.sendAlertingEmail(email, emailText); //ASYNC
        });
    }
}
