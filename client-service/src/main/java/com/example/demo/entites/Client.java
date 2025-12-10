package com.example.demo.entites;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

import java.time.LocalDate;
@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class Client {
    @Id
    private String cin; // utiliser CIN comme PK
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private double salaireMensuel;
    private String typeContrat; // CDI, CDD, CIVP
}