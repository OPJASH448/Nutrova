package com.nutrova.backend.dto;

import com.fasterxml.jackson.annotation.JsonRawValue;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class NutritionPlanApiResponse {

    private static final ObjectMapper mapper = new ObjectMapper();

    private boolean success;
    private boolean aiUsed;
    @JsonRawValue
    private String plan;
    private String message;

    public NutritionPlanApiResponse() {
    }

    public NutritionPlanApiResponse(boolean success, boolean aiUsed, String plan, String message) {
        this.success = success;
        this.aiUsed = aiUsed;
        this.plan = plan;
        this.message = message;
    }

    public static NutritionPlanApiResponse ok(JsonNode plan, boolean aiUsed) {
        try {
            return new NutritionPlanApiResponse(true, aiUsed, mapper.writeValueAsString(plan), null);
        } catch (JsonProcessingException e) {
            return new NutritionPlanApiResponse(false, false, null, "Failed to serialize plan");
        }
    }

    public static NutritionPlanApiResponse fail(String message) {
        return new NutritionPlanApiResponse(false, false, null, message);
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public boolean isAiUsed() {
        return aiUsed;
    }

    public void setAiUsed(boolean aiUsed) {
        this.aiUsed = aiUsed;
    }

    public String getPlan() {
        return plan;
    }

    public void setPlan(String plan) {
        this.plan = plan;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
