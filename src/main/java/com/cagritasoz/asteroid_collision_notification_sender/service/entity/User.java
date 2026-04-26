package com.cagritasoz.asteroid_collision_notification_sender.service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "users") // "user" is a reserved keyword in PostgreSQL (it refers to the current DB user). Hibernate would generate "CREATE TABLE user" which Postgres rejects with a syntax error on startup.
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;
    private String email;
    private boolean notificationEnabled;
}
