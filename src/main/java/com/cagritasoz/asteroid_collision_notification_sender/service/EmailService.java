package com.cagritasoz.asteroid_collision_notification_sender.service;

import com.cagritasoz.asteroid_collision_notification_sender.service.entity.Notification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender javaMailSender;

    @Value("${notification.service.from.email}")
    private String fromEmail;

    @Async("emailExecutor")
    public void sendAlertingEmail(String email, String emailText) {
        try {
            log.info("Thread {} is trying to send email to: {}", Thread.currentThread().getName(), email);
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(email);
            message.setSubject("Nasa Asteroid Alert");
            message.setText(emailText);
            javaMailSender.send(message);
            log.info("Sent alert email to {}, By thread {}", email, Thread.currentThread().getName());
        } catch (Exception e) {
            log.warn("Failed to send alert email", e);
        }


    }

    public String createEmailText(List<Notification> notificationList) {
        StringBuilder text = new StringBuilder();

        text.append("Asteroid Alert: \n");
        text.append("====================================\n");

        notificationList.forEach(notification -> {
            text.append("Asteroid ID: ").append(notification.getAsteroidId()).append("\n");
            text.append("Asteroid Name: ").append(notification.getAsteroidName()).append("\n");
            text.append("Estimated Diameter Average Meters: ").append(notification.getEstimatedDiameterAvgMeters()).append("\n");
            text.append("Close Approach Date: ").append(notification.getCloseApproachDate()).append("\n");
            text.append("Kilometers Per Second: ").append(notification.getKilometersPerSecond()).append("\n");
            text.append("Miss Distance In Kilometers: ").append(notification.getMissDistanceKilometers()).append("\n");
            text.append("====================================\n");
        });

        return text.toString();

    }
}
