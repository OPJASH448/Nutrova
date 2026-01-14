package com.nutrova.backend.dto;

import com.nutrova.backend.model.User;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class NutritionPlanRequest {

    @NotNull
    @Min(5)
    @Max(120)
    private Integer age;

    @NotNull
    @Min(50)
    @Max(250)
    private Integer heightCm;

    @NotNull
    @Min(1)
    @Max(500)
    private Double currentWeightKg;

    @NotNull
    @Min(1)
    @Max(500)
    private Double goalWeightKg;

    @NotNull
    private User.Sex sex;

    // Optional: helps tune calories if provided.
    // Allowed values: SEDENTARY, LIGHT, MODERATE, VERY_ACTIVE, ATHLETE
    private String activityLevel;

    public NutritionPlanRequest() {
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Integer getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(Integer heightCm) {
        this.heightCm = heightCm;
    }

    public Double getCurrentWeightKg() {
        return currentWeightKg;
    }

    public void setCurrentWeightKg(Double currentWeightKg) {
        this.currentWeightKg = currentWeightKg;
    }

    public Double getGoalWeightKg() {
        return goalWeightKg;
    }

    public void setGoalWeightKg(Double goalWeightKg) {
        this.goalWeightKg = goalWeightKg;
    }

    public User.Sex getSex() {
        return sex;
    }

    public void setSex(User.Sex sex) {
        this.sex = sex;
    }

    public String getActivityLevel() {
        return activityLevel;
    }

    public void setActivityLevel(String activityLevel) {
        this.activityLevel = activityLevel;
    }
}
