package com.example.demo.services;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;
import com.example.demo.dto.Client;
import com.example.demo.entites.ScoreRecord;
import com.example.demo.repository.ScoreRepository;

import java.util.HashMap;
import java.util.Map;

@Service
public class ScoringService {
    private final ScoreRepository repo;
    private final RestTemplate rest;

    public ScoringService(ScoreRepository repo){
        this.repo = repo;
        this.rest = new RestTemplate();
    }

    public ScoreRecord calculate(String dossierId, String clientId, double salaire, double mensualite, String dossierServiceUrl){
        System.out.println("=== DEBUT SCORING ===");
        System.out.println("DossierId: " + dossierId);
        System.out.println("ClientId: '" + clientId + "'");
        System.out.println("Salaire: " + salaire);
        System.out.println("Mensualite: " + mensualite);
        
        // ✅ Nettoyer le clientId (enlever espaces, trim)
        if(clientId == null || clientId.trim().isEmpty()){
            throw new IllegalArgumentException("ClientId est vide ou null");
        }
        clientId = clientId.trim();
        
        int score = 0;
        Map<String,Integer> details = new HashMap<>();
        
        // 1) Check blacklist
        try {
            // ✅ Utiliser UriComponentsBuilder pour encoder proprement
            String blackUrl = UriComponentsBuilder
                .fromHttpUrl("http://blacklist-service:8084")
                .path("/blacklist/{cin}")
                .buildAndExpand(clientId)
                .toUriString();
            
            System.out.println("Appel blacklist: " + blackUrl);
            
            Map<?,?> blackResp = rest.getForObject(blackUrl, Map.class);
            System.out.println("Réponse blacklist: " + blackResp);
            
            boolean blocked = blackResp != null && Boolean.TRUE.equals(blackResp.get("inBlacklist"));
            System.out.println("Client bloqué ? " + blocked);
            
            if(blocked){
                score = 0;
                details.put("blacklist", 0);
                
                ScoreRecord rec = new ScoreRecord();
                rec.setDossierId(dossierId);
                rec.setScore(score);
                rec.setEvaluation("ROUGE");
                rec.setDetails(details.toString());
                return repo.save(rec);
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur blacklist: " + e.getMessage());
            e.printStackTrace();
            // Continuer sans blacklist en cas d'erreur
        }

        // 2) Score basé sur le salaire
        if(salaire > 2000) { 
            score += 20; 
            details.put("salaire", 20); 
        } else if(salaire > 1000 && salaire <= 2000){ 
            score += 10; 
            details.put("salaire", 10); 
        } else {
            details.put("salaire", 0);
        }
        System.out.println("Score après salaire: " + score);

        // 3) Type de contrat
        try {
            // ✅ Utiliser UriComponentsBuilder
            String clientUrl = UriComponentsBuilder
                .fromHttpUrl("http://client-service:8081")
                .path("/clients/{cin}")
                .buildAndExpand(clientId)
                .toUriString();
            
            System.out.println("Appel client: " + clientUrl);
            
            Client client = rest.getForObject(clientUrl, Client.class);
            System.out.println("Client trouvé: " + (client != null ? client.getCin() : "null"));
            
            if(client != null && "CDI".equalsIgnoreCase(client.getTypeContrat())){
                score += 30; 
                details.put("contrat", 30);
                System.out.println("Contrat CDI détecté");
            } else {
                details.put("contrat", 0);
                System.out.println("Pas de CDI ou client null");
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur client service: " + e.getMessage());
            e.printStackTrace();
            details.put("contrat", 0);
        }
        System.out.println("Score après contrat: " + score);

        // 4) Ratio mensualité/salaire
        if(mensualite > 0 && salaire > 0){
            double ratio = mensualite / salaire;
            System.out.println("Ratio mensualité/salaire: " + ratio);
            
            if(ratio < 0.45){
                score += 50; 
                details.put("ratio", 50);
                System.out.println("Ratio acceptable");
            } else {
                details.put("ratio", 0);
                System.out.println("Ratio trop élevé");
            }
        } else {
            details.put("ratio", 0);
            System.out.println("Mensualité ou salaire invalide");
        }

        String evaluation = score < 50 ? "ROUGE" : "VERT";
        System.out.println("Score final: " + score + " - Evaluation: " + evaluation);
        
        ScoreRecord rec = new ScoreRecord();
        rec.setDossierId(dossierId);
        rec.setScore(score);
        rec.setEvaluation(evaluation);
        rec.setDetails(details.toString());
        
        ScoreRecord saved = repo.save(rec);
        System.out.println("=== FIN SCORING (ID: " + saved.getId() + ") ===");
        return saved;
    }
}