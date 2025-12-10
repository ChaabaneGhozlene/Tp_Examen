package com.example.demo.dto;

import lombok.Data;

@Data

public class Client {
    private String cin;
    private String nom;
    private String prenom;
    private String typeContrat; // CDI, CDD, CIVP
    private double salaireMensuel;
}
