package com.carrental.car_rentel.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;
    private String telephone;

    private boolean enabled = false;

    private String activationToken;
    @Column(name = "token_verification_expiry_date")
    private LocalDateTime verificationTokenExpiryDate;

    private String resetToken;
    @Column(name = "token_reset_expiry_date")
    private LocalDateTime resetTokenExpiryDate;



    @Column(unique = true)
    private String username;
    @Column(nullable = false)
    private String password;
    @Column(nullable = false)

    private String role;
}