package com.example.demo.entites;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class Dossier {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String clientId; // CIN
    private double montant;
    private int duree;
    private String baremeId;
    private double interet;
    private double mensualite;
    private String statut; // SIMULE, EN_ATTENTE_SCORING, ...
    private LocalDateTime createdAt = LocalDateTime.now();
}