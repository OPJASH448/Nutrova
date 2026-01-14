package com.nutrova.backend.controller;

import com.nutrova.backend.dto.AiGenerateRequest;
import com.nutrova.backend.dto.AiGenerateResponse;
import com.nutrova.backend.dto.NutritionPlanApiResponse;
import com.nutrova.backend.dto.NutritionPlanRequest;
import com.nutrova.backend.service.GeminiService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiController {

    private final GeminiService geminiService;

    @PostMapping("/generate")
    public ResponseEntity<AiGenerateResponse> generate(@Valid @RequestBody AiGenerateRequest request) {
        try {
            String text = geminiService.generateText(request);
            return ResponseEntity.ok(AiGenerateResponse.ok(text));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(AiGenerateResponse.fail(ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(AiGenerateResponse.fail("AI service error. Check backend logs for details."));
        }
    }

    @PostMapping("/nutrition-plan")
    public ResponseEntity<NutritionPlanApiResponse> nutritionPlan(@Valid @RequestBody NutritionPlanRequest request) {
        try {
            GeminiService.NutritionPlanResult result = geminiService.generateNutritionPlan(request);
            return ResponseEntity.ok(NutritionPlanApiResponse.ok(result.plan(), result.aiUsed()));
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(NutritionPlanApiResponse.fail(ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(NutritionPlanApiResponse.fail("AI service error. Check backend logs for details."));
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("AI API is working!");
    }
}
