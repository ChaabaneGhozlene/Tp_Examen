package com.example.demo.services;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.DTO.Bareme;
import com.example.demo.DTO.DossierRequest;
import com.example.demo.entites.Dossier;
import com.example.demo.repository.DossierRepository;

@Service
public class DossierService {

    private final DossierRepository repo;
    private final RestTemplate rest;

    public DossierService(DossierRepository repo){
        this.repo = repo;
        this.rest = new RestTemplate();
    }

    public Dossier create(DossierRequest req){
        // 1️⃣ Récupérer les barèmes applicables
        String url = String.format(
            "http://bareme-service:8082/baremes/applicables?montant=%s&duree=%d",
            req.getMontant(), req.getDuree()
        );

        Bareme[] liste;
        try {
            liste = rest.getForObject(url, Bareme[].class);
        } catch (RestClientException e) {
            throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Impossible de contacter le service Bareme", e
            );
        }

        if(liste == null || liste.length == 0) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Aucun barème applicable pour ce montant et cette durée"
            );
        }

        Bareme chosen = liste[0]; // déjà trié par taux croissant
        System.out.println("Barème choisi : " + chosen.getId() + ", taux = " + chosen.getTauxNominal());

        // 2️⃣ Calcul de la mensualité (type amortissement)
        double mensualite = calculMensualite(req.getMontant(), chosen.getTauxNominal(), req.getDuree());
        double interetTotal = mensualite * req.getDuree() - req.getMontant();

        // 3️⃣ Création du dossier
        Dossier d = new Dossier();
        d.setClientId(req.getClientId());
        d.setMontant(req.getMontant());
        d.setDuree(req.getDuree());
        d.setBaremeId(chosen.getId());
        d.setInteret(interetTotal);
        d.setMensualite(mensualite);
        d.setStatut("SIMULE");

        return repo.save(d);
    }

    /**
     * Calcul de la mensualité selon un prêt amortissable
     * @param montant Montant du prêt
     * @param tauxAnnuel Taux annuel en pourcentage
     * @param duree Mois de remboursement
     * @return mensualité
     */
    private double calculMensualite(double montant, double tauxAnnuel, int duree){
        double tauxMensuel = tauxAnnuel / 12 / 100.0;
        if(tauxMensuel == 0) return montant / duree; // cas taux 0
        return montant * tauxMensuel / (1 - Math.pow(1 + tauxMensuel, -duree));
    }
}
