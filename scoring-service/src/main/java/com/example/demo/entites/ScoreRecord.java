package com.example.demo.entites;

import lombok.*;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor
public class ScoreRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    private String dossierId;
    private int score; // 0..100
    private String evaluation; // VERT/ROUGE
    private String details; // JSON string optional
    private LocalDateTime createdAt = LocalDateTime.now();
}