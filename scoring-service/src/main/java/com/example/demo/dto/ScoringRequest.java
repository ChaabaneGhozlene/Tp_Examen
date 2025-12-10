package com.example.demo.dto;

import lombok.Data;

@Data
public class ScoringRequest {
    private String dossierId;
    private String clientId;
    private double salaire;
    private double mensualite;
    private String dossierServiceUrl; // optional
}
