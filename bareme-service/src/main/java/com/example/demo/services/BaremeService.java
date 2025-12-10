package com.example.demo.services;
import org.springframework.stereotype.Service;

import com.example.demo.entites.Bareme;
import com.example.demo.repository.BaremeRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BaremeService {
    private final BaremeRepository repo;
    public BaremeService(BaremeRepository repo){ this.repo = repo; }

    public Bareme save(Bareme b){ return repo.save(b); }
    public List<Bareme> findApplicables(double montant, int duree){
        return repo.findByActifTrue().stream()
          .filter(b -> duree >= b.getDureeMin() && duree <= b.getDureeMax()
                    && montant >= b.getMontantMin() && montant <= b.getMontantMax())
          .sorted((a,b) -> Double.compare(a.getTauxNominal(), b.getTauxNominal()))
          .collect(Collectors.toList());
    }
}