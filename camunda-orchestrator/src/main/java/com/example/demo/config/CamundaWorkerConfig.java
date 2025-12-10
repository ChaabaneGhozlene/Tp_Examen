package com.example.demo.config;
import org.camunda.bpm.client.ExternalTaskClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class CamundaWorkerConfig {

    @Value("${camunda.bpm.client.base-url:http://camunda:8080/engine-rest}")
    private String camundaUrl;

    @Value("${camunda.bpm.client.worker-id:orchestrator-worker}")
    private String workerId;

    @Bean
    public ExternalTaskClient externalTaskClient() {
        return ExternalTaskClient.create()
                .baseUrl(camundaUrl)
                .workerId(workerId)
                .asyncResponseTimeout(10000)
                .lockDuration(20000)
                .maxTasks(10)
                .build();
    }

    @Bean
    public WebClient webClient() {
        return WebClient.builder()
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(16 * 1024 * 1024))
                .build();
    }
}
