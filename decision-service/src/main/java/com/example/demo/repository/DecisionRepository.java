package com.example.demo.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entites.Decision;

public interface DecisionRepository extends JpaRepository<Decision, String> {
    
}
