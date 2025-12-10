package com.example.demo.controller;

import org.springframework.web.bind.annotation.*;

import com.example.demo.DTO.DossierRequest;
import com.example.demo.entites.Dossier;
import com.example.demo.services.DossierService;

@RestController
@RequestMapping("/dossiers")
public class DossierController {
    private final DossierService svc;
    public DossierController(DossierService svc){ this.svc = svc; }

    @PostMapping
    public Dossier create(@RequestBody DossierRequest req){
        return svc.create(req);
    }
}