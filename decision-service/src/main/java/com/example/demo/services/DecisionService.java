package com.example.demo.services;

import org.springframework.stereotype.Service;

import com.example.demo.entites.Decision;
import com.example.demo.repository.DecisionRepository;

@Service
public class DecisionService {
    private final DecisionRepository repo;
    public DecisionService(DecisionRepository repo){ this.repo = repo; }
    public Decision save(Decision d){ return repo.save(d); }
}
