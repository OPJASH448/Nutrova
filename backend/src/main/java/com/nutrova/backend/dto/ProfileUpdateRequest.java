package com.nutrova.backend.dto;

import com.nutrova.backend.model.User;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class ProfileUpdateRequest {

    @NotNull
    @Min(1)
    @Max(500)
    private Double currentWeightKg;

    @NotNull
    @Min(1)
    @Max(500)
    private Double goalWeightKg;

    @NotNull
    @Min(50)
    @Max(250)
    private Integer heightCm;

    @NotNull
    @Min(5)
    @Max(120)
    private Integer age;

    @NotNull
    private User.Sex sex;

    public ProfileUpdateRequest() {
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

    public Integer getHeightCm() {
        return heightCm;
    }

    public void setHeightCm(Integer heightCm) {
        this.heightCm = heightCm;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public User.Sex getSex() {
        return sex;
    }

    public void setSex(User.Sex sex) {
        this.sex = sex;
    }
}
