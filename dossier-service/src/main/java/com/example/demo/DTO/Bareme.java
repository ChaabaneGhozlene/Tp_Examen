package com.example.demo.DTO;

import lombok.Data;

@Data
public class Bareme {
    private String id;
    private double tauxNominal;
    private int dureeMin;
    private int dureeMax;
    private double montantMin;
    private double montantMax;
}