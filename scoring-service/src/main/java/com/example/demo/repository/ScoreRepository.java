package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entites.ScoreRecord;

import java.util.Optional;

@Repository
public interface ScoreRepository extends JpaRepository<ScoreRecord, String> {

    // Récupérer le score par référence de dossier
    Optional<ScoreRecord> findByDossierId(String dossierId);
}
