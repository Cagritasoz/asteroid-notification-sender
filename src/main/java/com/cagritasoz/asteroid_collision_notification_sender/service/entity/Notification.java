package com.cagritasoz.asteroid_collision_notification_sender.service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "notification")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String asteroidId;
    private String asteroidName;
    private double estimatedDiameterAvgMeters;
    private LocalDate closeApproachDate;
    private double kilometersPerSecond;
    private BigDecimal missDistanceKilometers;
    private boolean emailSent;
}
