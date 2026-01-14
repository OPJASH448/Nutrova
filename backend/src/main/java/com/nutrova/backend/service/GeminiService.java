package com.nutrova.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.nutrova.backend.dto.AiGenerateRequest;
import com.nutrova.backend.dto.NutritionPlanRequest;
import com.nutrova.backend.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;

@Service
public class GeminiService {

    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    @Value("${gemini.api-key:}")
    private String apiKey;

    @Value("${gemini.model:gemini-2.0-flash}")
    private String model;

    public GeminiService(
            @Value("${gemini.base-url:https://generativelanguage.googleapis.com}") String baseUrl
    ) {
        this.restClient = RestClient.builder()
            .baseUrl(baseUrl)
            .build();
    }

    public String generateText(AiGenerateRequest request) {
        if (!StringUtils.hasText(apiKey)) {
            throw new IllegalStateException("Gemini API key is not configured. Set GEMINI_API_KEY environment variable.");
        }

        GeminiGenerateContentRequest body = GeminiGenerateContentRequest.from(request.getPrompt(), request.getTemperature(), request.getMaxOutputTokens());

        try {
            GeminiGenerateContentResponse response = restClient
                    .post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1beta/models/{model}:generateContent")
                            .queryParam("key", apiKey)
                            .build(model))
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(GeminiGenerateContentResponse.class);

            if (response == null || response.candidates == null || response.candidates.isEmpty()) {
                return "";
            }

            GeminiCandidate first = response.candidates.get(0);
            if (first == null || first.content == null || first.content.parts == null || first.content.parts.isEmpty()) {
                return "";
            }

            GeminiPart part = first.content.parts.get(0);
            return part != null && part.text != null ? part.text : "";
        } catch (RestClientResponseException ex) {
            // Do not include the API key in any error output.
            String msg = ex.getResponseBodyAsString();
            throw new RuntimeException("Gemini request failed (HTTP " + ex.getStatusCode().value() + "): " + (msg == null ? "" : msg), ex);
        }
    }

    public record NutritionPlanResult(JsonNode plan, boolean aiUsed) {
    }

    public NutritionPlanResult generateNutritionPlan(NutritionPlanRequest request) {
        if (!StringUtils.hasText(apiKey)) {
            throw new IllegalStateException("Gemini API key is not configured. Set GEMINI_API_KEY environment variable.");
        }

        ObjectNode baseline = buildBaselinePlan(request);

        String prompt = buildNutritionPrompt(request, baseline);

        AiGenerateRequest aiReq = new AiGenerateRequest(prompt, 0.2, 900);

        try {
            String text = generateText(aiReq);
            JsonNode parsed = tryParseJson(text);
            if (parsed != null && parsed.isObject()) {
                return new NutritionPlanResult(parsed, true);
            }
            return new NutritionPlanResult(baseline, false);
        } catch (Exception ex) {
            // Fall back to deterministic plan.
            return new NutritionPlanResult(baseline, false);
        }
    }

    private JsonNode tryParseJson(String text) {
        if (!StringUtils.hasText(text)) {
            return null;
        }

        try {
            return objectMapper.readTree(text);
        } catch (Exception ignored) {
            // Try extracting the first JSON object from a messy response.
            int start = text.indexOf('{');
            int end = text.lastIndexOf('}');
            if (start >= 0 && end > start) {
                String candidate = text.substring(start, end + 1);
                try {
                    return objectMapper.readTree(candidate);
                } catch (Exception ignoredAgain) {
                    return null;
                }
            }
            return null;
        }
    }

    private String buildNutritionPrompt(NutritionPlanRequest request, ObjectNode baseline) {
        return "You are a nutrition planning assistant for a fitness app.\n" +
                "Return ONLY valid JSON. No markdown, no comments, no extra text.\n" +
                "Use the provided baseline JSON exactly for all numeric target fields; you may add helpful fields, but do not remove any existing keys.\n" +
                "If you must change anything, only add 'notes' or 'meal_guidelines'.\n" +
                "\n" +
                "User input (metric):\n" +
                "- age: " + request.getAge() + "\n" +
                "- heightCm: " + request.getHeightCm() + "\n" +
                "- currentWeightKg: " + request.getCurrentWeightKg() + "\n" +
                "- goalWeightKg: " + request.getGoalWeightKg() + "\n" +
                "- sex: " + request.getSex() + "\n" +
                (request.getActivityLevel() != null ? "- activityLevel: " + request.getActivityLevel() + "\n" : "") +
                "\n" +
                "Baseline JSON (keep targets identical):\n" +
                baseline.toString() +
                "\n\n" +
                "Requirements:\n" +
                "- Keep 'targets' numbers exactly as in baseline.\n" +
                "- Add 'meal_guidelines' with an example day (3 meals + 1 snack) using common foods.\n" +
                "- Add 4-8 short 'notes' that are safe, practical, and not medical claims.\n" +
                "- Output must be strict JSON object.";
    }

    private ObjectNode buildBaselinePlan(NutritionPlanRequest request) {
        String activity = request.getActivityLevel() != null ? request.getActivityLevel().trim().toUpperCase() : "SEDENTARY";
        double activityMultiplier = switch (activity) {
            case "LIGHT" -> 1.375;
            case "MODERATE" -> 1.55;
            case "VERY_ACTIVE" -> 1.725;
            case "ATHLETE" -> 1.9;
            default -> 1.2;
        };

        double bmr = mifflinStJeorBmr(request.getSex(), request.getCurrentWeightKg(), request.getHeightCm(), request.getAge());
        double tdee = bmr * activityMultiplier;

        double delta = request.getGoalWeightKg() - request.getCurrentWeightKg();
        String direction = Math.abs(delta) < 0.25 ? "maintain" : (delta < 0 ? "loss" : "gain");

        double weeklyKg = switch (direction) {
            case "loss" -> 0.5;
            case "gain" -> 0.25;
            default -> 0.0;
        };
        double dailyCalorieAdjustment = switch (direction) {
            case "loss" -> -500.0;
            case "gain" -> 300.0;
            default -> 0.0;
        };

        double targetCalories = tdee + dailyCalorieAdjustment;
        double minCalories = switch (request.getSex()) {
            case FEMALE -> 1200.0;
            case MALE -> 1500.0;
            case OTHER -> 1300.0;
        };
        targetCalories = clamp(targetCalories, minCalories, 4500.0);

        // Macro targets based on goal weight.
        double proteinG = Math.max(1.6 * request.getGoalWeightKg(), 80.0);
        double fatG = Math.max(0.8 * request.getGoalWeightKg(), 45.0);
        double satFatMaxG = Math.min(20.0, (targetCalories * 0.10) / 9.0);

        double remainingForCarbs = targetCalories - (proteinG * 4.0) - (fatG * 9.0);
        double carbsG = Math.max(0.0, remainingForCarbs / 4.0);

        double fiberG = Math.round((targetCalories / 1000.0) * 14.0);
        double waterLiters = clamp((request.getCurrentWeightKg() * 0.035) + (activityMultiplier >= 1.55 ? 0.5 : 0.0), 1.5, 5.0);

        int sodiumMaxMg = 2300;
        double addedSugarMaxG = Math.round((targetCalories * 0.10) / 4.0);

        int estWeeks = 0;
        if (weeklyKg > 0.0) {
            estWeeks = (int) Math.ceil(Math.abs(delta) / weeklyKg);
        }

        ObjectNode root = objectMapper.createObjectNode();
        root.put("version", "1.0");
        root.put("generated_by", "nutrova_gemini");
        root.put("units", "metric");

        ObjectNode input = root.putObject("input");
        input.put("age", request.getAge());
        input.put("height_cm", request.getHeightCm());
        input.put("current_weight_kg", request.getCurrentWeightKg());
        input.put("goal_weight_kg", request.getGoalWeightKg());
        input.put("sex", request.getSex().name());
        input.put("activity_level", activity);

        ObjectNode calc = root.putObject("calculations");
        calc.put("bmr_kcal", round0(bmr));
        calc.put("tdee_kcal", round0(tdee));
        calc.put("activity_multiplier", activityMultiplier);

        ObjectNode timeline = root.putObject("timeline");
        timeline.put("goal_direction", direction);
        timeline.put("weekly_change_kg", weeklyKg);
        timeline.put("estimated_weeks", estWeeks);

        ObjectNode targets = root.putObject("targets");
        targets.put("daily_calories_kcal", round0(targetCalories));
        targets.put("water_liters_per_day", round1(waterLiters));
        targets.put("protein_g", round0(proteinG));
        targets.put("carbs_g", round0(carbsG));
        targets.put("total_fat_g", round0(fatG));
        targets.put("saturated_fat_g_max", round0(satFatMaxG));
        targets.put("fiber_g", (int) fiberG);
        targets.put("sodium_mg_max", sodiumMaxMg);
        targets.put("added_sugar_g_max", (int) addedSugarMaxG);

        root.put("disclaimer", "General guidance only. For medical conditions, pregnancy, eating disorders, or rapid weight change goals, consult a clinician/dietitian.");

        ArrayNode notes = root.putArray("notes");
        notes.add("Prioritize whole foods and consistent meal timing.");
        notes.add("Aim for protein at each meal to support satiety.");
        notes.add("Adjust calories by 100–200 kcal after 2 weeks if weight trend stalls.");
        notes.add("Combine strength training with walking for best results.");

        return root;
    }

    private double mifflinStJeorBmr(User.Sex sex, double weightKg, int heightCm, int age) {
        double base = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * age);
        return switch (sex) {
            case MALE -> base + 5.0;
            case FEMALE -> base - 161.0;
            case OTHER -> base - 78.0;
        };
    }

    private double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    private int round0(double v) {
        return (int) Math.round(v);
    }

    private double round1(double v) {
        return Math.round(v * 10.0) / 10.0;
    }

    // --- Minimal request/response DTOs for the Gemini REST API ---

    static class GeminiGenerateContentRequest {
        public List<GeminiContent> contents;
        public GeminiGenerationConfig generationConfig;

        static GeminiGenerateContentRequest from(String prompt, Double temperature, Integer maxOutputTokens) {
            GeminiGenerateContentRequest req = new GeminiGenerateContentRequest();
            req.contents = List.of(GeminiContent.user(prompt));

            boolean hasTemp = temperature != null;
            boolean hasMax = maxOutputTokens != null;
            if (hasTemp || hasMax) {
                GeminiGenerationConfig cfg = new GeminiGenerationConfig();
                if (hasTemp) {
                    cfg.temperature = temperature;
                }
                if (hasMax) {
                    cfg.maxOutputTokens = maxOutputTokens;
                }
                req.generationConfig = cfg;
            }

            return req;
        }
    }

    static class GeminiGenerationConfig {
        public Double temperature;
        public Integer maxOutputTokens;
    }

    static class GeminiContent {
        public String role;
        public List<GeminiPart> parts;

        static GeminiContent user(String text) {
            GeminiContent c = new GeminiContent();
            c.role = "user";
            c.parts = List.of(GeminiPart.text(text));
            return c;
        }
    }

    static class GeminiPart {
        public String text;

        static GeminiPart text(String text) {
            GeminiPart p = new GeminiPart();
            p.text = text;
            return p;
        }
    }

    static class GeminiGenerateContentResponse {
        public List<GeminiCandidate> candidates;
    }

    static class GeminiCandidate {
        public GeminiContent content;
    }
}
