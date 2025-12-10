package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entites.Bareme;

import java.util.List;
public interface BaremeRepository extends JpaRepository<Bareme, String> {
    List<Bareme> findByActifTrue();
}
