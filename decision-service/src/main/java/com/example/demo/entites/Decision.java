package com.example.demo.entites;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class Decision {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String dossierId;
    private String statut; // ACCEPTATION / REFUS
    private LocalDateTime dateDecision = LocalDateTime.now();
    private String motif;
}
