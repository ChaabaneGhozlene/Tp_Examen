package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
@SpringBootApplication
public class CamundaOrchestratorApplication {

    public static void main(String[] args) {
        SpringApplication.run(CamundaOrchestratorApplication.class, args);
        System.out.println("===========================================");
        System.out.println("Camunda Orchestrator démarré avec succès!");
        System.out.println("===========================================");
    }
}