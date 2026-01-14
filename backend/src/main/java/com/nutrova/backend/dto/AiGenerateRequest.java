package com.nutrova.backend.dto;

import jakarta.validation.constraints.NotBlank;

public class AiGenerateRequest {

    @NotBlank(message = "Prompt is required")
    private String prompt;

    private Double temperature;
    private Integer maxOutputTokens;

    public AiGenerateRequest() {
    }

    public AiGenerateRequest(String prompt, Double temperature, Integer maxOutputTokens) {
        this.prompt = prompt;
        this.temperature = temperature;
        this.maxOutputTokens = maxOutputTokens;
    }

    public String getPrompt() {
        return prompt;
    }

    public void setPrompt(String prompt) {
        this.prompt = prompt;
    }

    public Double getTemperature() {
        return temperature;
    }

    public void setTemperature(Double temperature) {
        this.temperature = temperature;
    }

    public Integer getMaxOutputTokens() {
        return maxOutputTokens;
    }

    public void setMaxOutputTokens(Integer maxOutputTokens) {
        this.maxOutputTokens = maxOutputTokens;
    }
}
