package com.cagritasoz.asteroid_collision_notification_sender.repository;

import com.cagritasoz.asteroid_collision_notification_sender.service.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByEmailSent(boolean b);
}
