package com.example.demo.entites;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class Bareme {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private double tauxNominal; // ex 1.5 pour 1.5%
    private int dureeMin;
    private int dureeMax;
    private double montantMin;
    private double montantMax;
    private boolean actif = true;
}
