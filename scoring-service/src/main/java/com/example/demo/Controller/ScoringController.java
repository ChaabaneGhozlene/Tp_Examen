package com.example.demo.Controller;

import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.ScoringRequest;
import com.example.demo.entites.ScoreRecord;
import com.example.demo.services.ScoringService;

@RestController
@RequestMapping("/scoring")
public class ScoringController {
    private final ScoringService svc;
    public ScoringController(ScoringService svc){ this.svc = svc; }

    @PostMapping("/calc")
    public ScoreRecord calc(@RequestBody ScoringRequest req){
        return svc.calculate(req.getDossierId(), req.getClientId(), req.getSalaire(), req.getMensualite(), req.getDossierServiceUrl());
    }
}
