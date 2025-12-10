package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entites.Dossier;
public interface DossierRepository extends JpaRepository<Dossier, String> {}
