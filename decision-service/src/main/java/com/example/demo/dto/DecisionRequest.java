package com.example.demo.dto;

import lombok.Data;

@Data
public class DecisionRequest {
    private String dossierId;
    private String evaluation; // VERT / ROUGE
    private String motif;
}