package com.nutritrack.nutriTrack.model;

import java.util.UUID;

public record UserProfile(
        String id,
        Integer age,
        String sex,
        Double weight,
        Double height,
        String activityLevel,
        String goal
) 
{
    public UserProfile {
        if (id == null || id.isBlank()) {
            id = UUID.randomUUID().toString();
        }
    }
}
