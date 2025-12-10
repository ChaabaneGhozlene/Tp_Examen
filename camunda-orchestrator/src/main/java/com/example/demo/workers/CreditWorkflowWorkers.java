package com.example.demo.workers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.camunda.bpm.client.ExternalTaskClient;
import org.camunda.bpm.client.task.ExternalTask;
import org.camunda.bpm.client.task.ExternalTaskService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * Workers Camunda pour orchestrer le workflow d'octroi de crédit
 */
@Component
public class CreditWorkflowWorkers {

    private static final Logger log = LoggerFactory.getLogger(CreditWorkflowWorkers.class);

    private final ExternalTaskClient client;
    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // URLs des 6 microservices
    @Value("${services.client-service.url:http://client-service:8080}")
    private String clientServiceUrl;

    @Value("${services.bareme-service.url:http://bareme-service:8082}")
    private String baremeServiceUrl;

    @Value("${services.dossier-service.url:http://dossier-service:8083}")
    private String dossierServiceUrl;

    @Value("${services.blacklist-service.url:http://blacklist-service:8084}")
    private String blacklistServiceUrl;

    @Value("${services.scoring-service.url:http://scoring-service:8080}")
    private String scoringServiceUrl;

    @Value("${services.decision-service.url:http://decision-service:8086}")
    private String decisionServiceUrl;

    public CreditWorkflowWorkers(ExternalTaskClient client, WebClient webClient) {
        this.client = client;
        this.webClient = webClient;
    }

    @PostConstruct
    public void startWorkers() {
        log.info("═══════════════════════════════════════════════");
        log.info("Démarrage des Workers Camunda");
        log.info("═══════════════════════════════════════════════");
        
        client.subscribe("get-or-create-client")
                .lockDuration(10000)
                .handler(this::handleGetOrCreateClient)
                .open();
        log.info("✓ Worker 'get-or-create-client' démarré");

        client.subscribe("select-bareme")
                .lockDuration(10000)
                .handler(this::handleSelectBareme)
                .open();
        log.info("✓ Worker 'select-bareme' démarré");

        client.subscribe("create-dossier")
                .lockDuration(10000)
                .handler(this::handleCreateDossier)
                .open();
        log.info("✓ Worker 'create-dossier' démarré");

        client.subscribe("check-blacklist")
                .lockDuration(10000)
                .handler(this::handleCheckBlacklist)
                .open();
        log.info("✓ Worker 'check-blacklist' démarré");

        client.subscribe("score-zero")
                .lockDuration(10000)
                .handler(this::handleScoreZero)
                .open();
        log.info("✓ Worker 'score-zero' démarré");

        client.subscribe("calculate-score")
                .lockDuration(10000)
                .handler(this::handleCalculateScore)
                .open();
        log.info("✓ Worker 'calculate-score' démarré");

        client.subscribe("make-decision")
                .lockDuration(10000)
                .handler(this::handleMakeDecision)
                .open();
        log.info("✓ Worker 'make-decision' démarré");

        log.info("═══════════════════════════════════════════════");
        log.info("Tous les workers sont prêts!");
        log.info("═══════════════════════════════════════════════");
    }

    private void handleGetOrCreateClient(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        try {
            log.info("WORKER 1: Récupérer/Créer Client");
        
        // Essayer plusieurs noms de variables
        String cin = (String) externalTask.getVariable("clientCin");
        if (cin == null) {
            cin = (String) externalTask.getVariable("cin");
        }
        
        // Debug: afficher toutes les variables
        log.info("→ Toutes les variables: {}", externalTask.getAllVariables());
        log.info("→ CIN du client: {}", cin);
        
        if (cin == null || cin.isEmpty()) {
            throw new RuntimeException("CIN est null ou vide");
        }

            String clientJson = webClient.get()
                    .uri(clientServiceUrl + "/clients/" + cin)
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                            response -> Mono.error(new RuntimeException("Client service error")))
                    .bodyToMono(String.class)
                    .block();

            JsonNode clientNode = objectMapper.readTree(clientJson);
            
            Map<String, Object> variables = new HashMap<>();
            variables.put("clientId", clientNode.get("cin").asText());
            variables.put("salaire", clientNode.get("salaireMensuel").asDouble());
            variables.put("typeContrat", clientNode.get("typeContrat").asText());
            variables.put("clientData", clientJson);

            externalTaskService.complete(externalTask, variables);
            log.info("✓ Tâche complétée");
            
        } catch (Exception e) {
            log.error("✗ Erreur: {}", e.getMessage());
            externalTaskService.handleFailure(externalTask, 
                "Erreur client: " + e.getMessage(), 
                e.getMessage(), 3, 5000);
        }
    }

    private void handleSelectBareme(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        try {
            log.info("WORKER 2: Sélectionner Barème");
            
            Double montant = (Double) externalTask.getVariable("montant");
            Integer duree = (Integer) externalTask.getVariable("duree");

            String baremeJson = webClient.get()
                    .uri(baremeServiceUrl + "/baremes/select?montant=" + montant + "&duree=" + duree)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode baremeNode = objectMapper.readTree(baremeJson);
            
            Map<String, Object> variables = new HashMap<>();
            variables.put("baremeId", baremeNode.get("reference").asText());
            variables.put("tauxNominal", baremeNode.get("tauxNominal").asDouble());

            externalTaskService.complete(externalTask, variables);
            log.info("✓ Tâche complétée");
            
        } catch (Exception e) {
            log.error("✗ Erreur: {}", e.getMessage());
            externalTaskService.handleFailure(externalTask, 
                "Erreur barème: " + e.getMessage(), 
                e.getMessage(), 3, 5000);
        }
    }

    private void handleCreateDossier(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        try {
            log.info("WORKER 3: Créer Dossier");
            
            String clientId = (String) externalTask.getVariable("clientId");
            Double montant = (Double) externalTask.getVariable("montant");
            Integer duree = (Integer) externalTask.getVariable("duree");
            String baremeId = (String) externalTask.getVariable("baremeId");
            Double tauxNominal = (Double) externalTask.getVariable("tauxNominal");

            Map<String, Object> dossierRequest = new HashMap<>();
            dossierRequest.put("referenceClient", clientId);
            dossierRequest.put("montantCredit", montant);
            dossierRequest.put("dureeCredit", duree);
            dossierRequest.put("referenceBareme", baremeId);
            dossierRequest.put("tauxNominal", tauxNominal);

            String dossierJson = webClient.post()
                    .uri(dossierServiceUrl + "/dossiers")
                    .bodyValue(dossierRequest)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode dossierNode = objectMapper.readTree(dossierJson);
            
            Map<String, Object> variables = new HashMap<>();
            variables.put("dossierId", dossierNode.get("reference").asText());
            variables.put("mensualite", dossierNode.get("mensualite").asDouble());

            externalTaskService.complete(externalTask, variables);
            log.info("✓ Tâche complétée");
            
        } catch (Exception e) {
            log.error("✗ Erreur: {}", e.getMessage());
            externalTaskService.handleFailure(externalTask, 
                "Erreur dossier: " + e.getMessage(), 
                e.getMessage(), 3, 5000);
        }
    }

    private void handleCheckBlacklist(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        try {
            log.info("WORKER 4: Vérifier Blacklist");
            
            String cin = (String) externalTask.getVariable("clientId");

            String response = webClient.get()
                    .uri(blacklistServiceUrl + "/blacklist/check/" + cin)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode responseNode = objectMapper.readTree(response);
            boolean inBlacklist = responseNode.get("inBlacklist").asBoolean();
            
            Map<String, Object> variables = new HashMap<>();
            variables.put("inBlacklist", inBlacklist);

            externalTaskService.complete(externalTask, variables);
            log.info("✓ Tâche complétée");
            
        } catch (Exception e) {
            log.error("✗ Erreur: {}", e.getMessage());
            externalTaskService.handleFailure(externalTask, 
                "Erreur blacklist: " + e.getMessage(), 
                e.getMessage(), 3, 5000);
        }
    }

    private void handleScoreZero(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        try {
            log.info("WORKER 5a: Score Zéro");
            
            String dossierId = (String) externalTask.getVariable("dossierId");

            Map<String, Object> scoreRequest = new HashMap<>();
            scoreRequest.put("referenceDossier", dossierId);
            scoreRequest.put("score", 0);
            scoreRequest.put("evaluation", "ROUGE");

            webClient.post()
                    .uri(scoringServiceUrl + "/scores")
                    .bodyValue(scoreRequest)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            Map<String, Object> variables = new HashMap<>();
            variables.put("score", 0);
            variables.put("evaluation", "ROUGE");

            externalTaskService.complete(externalTask, variables);
            log.info("✓ Tâche complétée");
            
        } catch (Exception e) {
            log.error("✗ Erreur: {}", e.getMessage());
            externalTaskService.handleFailure(externalTask, 
                "Erreur score: " + e.getMessage(), 
                e.getMessage(), 3, 5000);
        }
    }

    private void handleCalculateScore(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        try {
            log.info("WORKER 5b: Calculer Score");
            
            String dossierId = (String) externalTask.getVariable("dossierId");
            Double salaire = (Double) externalTask.getVariable("salaire");
            String typeContrat = (String) externalTask.getVariable("typeContrat");
            Double mensualite = (Double) externalTask.getVariable("mensualite");

            Map<String, Object> scoreRequest = new HashMap<>();
            scoreRequest.put("referenceDossier", dossierId);
            scoreRequest.put("salaire", salaire);
            scoreRequest.put("typeContrat", typeContrat);
            scoreRequest.put("mensualite", mensualite);

            String scoreJson = webClient.post()
                    .uri(scoringServiceUrl + "/scores/calculate")
                    .bodyValue(scoreRequest)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode scoreNode = objectMapper.readTree(scoreJson);
            
            Map<String, Object> variables = new HashMap<>();
            variables.put("score", scoreNode.get("score").asInt());
            variables.put("evaluation", scoreNode.get("evaluation").asText());

            externalTaskService.complete(externalTask, variables);
            log.info("✓ Tâche complétée");
            
        } catch (Exception e) {
            log.error("✗ Erreur: {}", e.getMessage());
            externalTaskService.handleFailure(externalTask, 
                "Erreur calcul score: " + e.getMessage(), 
                e.getMessage(), 3, 5000);
        }
    }

    private void handleMakeDecision(ExternalTask externalTask, ExternalTaskService externalTaskService) {
        try {
            log.info("WORKER 6: Prendre Décision");
            
            String dossierId = (String) externalTask.getVariable("dossierId");
            String evaluation = (String) externalTask.getVariable("evaluation");

            Map<String, Object> decisionRequest = new HashMap<>();
            decisionRequest.put("referenceDemande", dossierId);
            decisionRequest.put("evaluation", evaluation);

            String decisionJson = webClient.post()
                    .uri(decisionServiceUrl + "/decisions")
                    .bodyValue(decisionRequest)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            JsonNode decisionNode = objectMapper.readTree(decisionJson);
            
            Map<String, Object> variables = new HashMap<>();
            variables.put("statutDecision", decisionNode.get("statutDecision").asText());

            externalTaskService.complete(externalTask, variables);
            log.info("✓ Décision: {}", decisionNode.get("statutDecision").asText());
            
        } catch (Exception e) {
            log.error("✗ Erreur: {}", e.getMessage());
            externalTaskService.handleFailure(externalTask, 
                "Erreur décision: " + e.getMessage(), 
                e.getMessage(), 3, 5000);
        }
    }
}