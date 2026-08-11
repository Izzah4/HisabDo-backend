package com.hisabdo.backend.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Placeholder entity — fields to be finalized during implementation phase.
 * See Day8-Capstone-HisabDo-Architecture.md section 3 (Entity List).
 */
@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String businessName;

    @Column(unique = true)
    private String email;

    private String phone;

    private String passwordHash;

    private String language;

    private String currency;

    private LocalDateTime createdAt;
}
