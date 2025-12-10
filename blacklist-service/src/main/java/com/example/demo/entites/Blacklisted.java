package com.example.demo.entites;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class Blacklisted {
    @Id
    private String cin;
    private String raison;
}