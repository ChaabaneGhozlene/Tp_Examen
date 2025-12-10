package com.example.demo.DTO;

import lombok.Data;

@Data
public class DossierRequest {
    private String clientId;
    private double montant;
    private int duree;
}