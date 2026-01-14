package com.nutrova.backend.dto;

import com.nutrova.backend.model.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    
    private String id;
    private String username;
    private String email;

    private Double currentWeightKg;
    private Double goalWeightKg;
    private Integer heightCm;
    private Integer age;
    private String sex;
    
    public UserResponse(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();

        this.currentWeightKg = user.getCurrentWeightKg();
        this.goalWeightKg = user.getGoalWeightKg();
        this.heightCm = user.getHeightCm();
        this.age = user.getAge();
        this.sex = user.getSex() != null ? user.getSex().name() : null;
    }
}
