package com.example.demo.Controller;
import org.springframework.web.bind.annotation.*;

import com.example.demo.entites.Bareme;
import com.example.demo.services.BaremeService;

import java.util.List;

@RestController
@RequestMapping("/baremes")
public class BaremeController {
    private final BaremeService svc;
    public BaremeController(BaremeService svc){ this.svc = svc; }

    @PostMapping
    public Bareme create(@RequestBody Bareme b){ return svc.save(b); }

    @GetMapping("/applicables")
    public List<Bareme> applicables(@RequestParam double montant, @RequestParam int duree){
        return svc.findApplicables(montant, duree);
    }
}