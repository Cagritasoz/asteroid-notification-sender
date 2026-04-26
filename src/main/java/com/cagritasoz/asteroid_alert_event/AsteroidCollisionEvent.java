package com.cagritasoz.asteroid_alert_event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AsteroidCollisionEvent {
    private String asteroidId;
    private String asteroidName;
    private double estimatedDiameterAvgMeters;
    private String closeApproachDate; //Better if String, Jackson needs a module to correctly serialize LocalDate.
    private double kilometersPerSecond;
    private double missDistanceKilometers;
}