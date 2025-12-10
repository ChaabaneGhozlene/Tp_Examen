package com.example.demo.Controller;

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import com.example.demo.dto.DecisionRequest;
import com.example.demo.entites.Decision;
import com.example.demo.services.DecisionService;
@RestController
@RequestMapping("/decisions")
public class DecisionController {
    private final DecisionService svc;
    public DecisionController(DecisionService svc){ this.svc = svc; }

    @PostMapping
    public Decision make(@RequestBody DecisionRequest req){
        Decision d = new Decision();
        d.setDossierId(req.getDossierId());
        d.setStatut(req.getEvaluation().equalsIgnoreCase("VERT") ? "ACCEPTATION":"REFUS");
        d.setMotif(req.getMotif());
        return svc.save(d);
    }
}