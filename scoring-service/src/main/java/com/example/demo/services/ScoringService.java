package com.example.demo.services;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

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
        // 1) check blacklist
        String blackUrl = "http://blacklist-service:8084/blacklist/" + clientId;
        Map<?,?> blackResp = rest.getForObject(blackUrl, Map.class);
        boolean blocked = blackResp != null && Boolean.TRUE.equals(blackResp.get("blocked"));
        int score = 0;
        Map<String,Integer> details = new HashMap<>();
        if(blocked){
            score = 0;
            details.put("blacklist", 0);
        } else {
            if(salaire > 2000) { score += 20; details.put("salaire", 20); }
            else if(salaire > 1000 && salaire <=2000){ score += 10; details.put("salaire", 10); }
            else details.put("salaire", 0);

            // On récupère le type contrat depuis client service
            String clientUrl = "http://client-service:8080/clients/" + clientId;
            Client client = rest.getForObject(clientUrl, Client.class);
            if(client != null && "CDI".equalsIgnoreCase(client.getTypeContrat())){
                score += 30; details.put("contrat", 30);
            } else details.put("contrat", 0);

            if(mensualite / salaire < 0.45){
                score += 50; details.put("ratio", 50);
            } else details.put("ratio", 0);
        }

        String evaluation = score < 50 ? "ROUGE" : "VERT";
        ScoreRecord rec = new ScoreRecord();
        rec.setDossierId(dossierId);
        rec.setScore(score);
        rec.setEvaluation(evaluation);
        rec.setDetails(details.toString());
        return repo.save(rec);
    }
}