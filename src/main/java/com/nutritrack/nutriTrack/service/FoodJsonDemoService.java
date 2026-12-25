package com.nutritrack.nutriTrack.service;

import org.springframework.stereotype.Service;

import com.nutritrack.nutriTrack.model.Food;

import tools.jackson.databind.json.JsonMapper;

@Service
public class FoodJsonDemoService {

    private final JsonMapper jsonMapper;

    public FoodJsonDemoService(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public String convertToJson(Food food) {
        return jsonMapper.writeValueAsString(food);
    }

    public Food convertToFood(String json) {
        return jsonMapper.readValue(json, Food.class);
    }
}