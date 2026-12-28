package com.nutritrack.nutriTrack.service;

import java.text.Normalizer;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.nutritrack.nutriTrack.model.DailyNutritionNeeds;
import com.nutritrack.nutriTrack.model.UserProfile;

@Service
public class DailyNutritionNeedsService {

    public DailyNutritionNeeds calculate(UserProfile profile) {

        if (profile == null
                || profile.age() == null
                || profile.sex() == null
                || profile.weight() == null
                || profile.height() == null
                || profile.activityLevel() == null
                || profile.goal() == null) {

            return unavailable("Completa tu perfil nutricional para consultar tus objetivos diarios.");
        }

        if (profile.age() < 18) {
            return unavailable("Para menores de 18 años, los objetivos nutricionales deben establecerse con orientación profesional.");
        }

        double weight = profile.weight();
        double height = profile.height();
        int age = profile.age();

        if (weight <= 0 || height <= 0) {
            return unavailable("Revisa tu peso y altura en tu perfil.");
        }

        String sex = normalize(profile.sex());
        String activity = normalize(profile.activityLevel());
        String goal = normalize(profile.goal());

        // Fórmula Mifflin-St Jeor
        double tmb = 10 * weight + 6.25 * height - 5 * age;

        if (sex.equals("M") || sex.equals("MALE")
                || sex.equals("MASCULINO") || sex.equals("HOMBRE")) {
            tmb += 5;

        } else if (sex.equals("F") || sex.equals("FEMALE")
                || sex.equals("FEMENINO") || sex.equals("MUJER")) {
            tmb -= 161;

        } else {
            return unavailable("Revisa el sexo registrado en tu perfil.");
        }

        // Factor de actividad
        double activityFactor = switch (activity) {
            case "SEDENTARY", "SEDENTARIO" -> 1.20;
            case "LIGHT", "LIGERO" -> 1.375;
            case "MODERATE", "MODERADO" -> 1.55;
            case "HIGH", "ALTO" -> 1.725;
            case "VERY_HIGH", "MUY_ALTO" -> 1.90;
            default -> 0;
        };

        if (activityFactor == 0) {
            return unavailable("Revisa tu nivel de actividad en tu perfil.");
        }

        double tdee = tmb * activityFactor;

        // Ajuste según objetivo
        double goalFactor = switch (goal) {
            case "LOSE_WEIGHT", "PERDER", "PERDER_PESO" -> 0.85;
            case "MAINTAIN_WEIGHT", "MANTENER", "MANTENER_PESO" -> 1.00;
            case "GAIN_MUSCLE", "GANAR", "GANAR_MASA", "GANAR_PESO" -> 1.10;
            default -> 0;
        };

        if (goalFactor == 0) {
            return unavailable("Revisa tu objetivo nutricional en tu perfil.");
        }

        double calories = tdee * goalFactor;

        // Macronutrientes estimados
        double protein = weight * 1.8;
        double fats = weight * 0.8;
        double carbohydrates =
                (calories - (protein * 4) - (fats * 9)) / 4;

        if (carbohydrates < 0) {
            return unavailable("No se pudo obtener una distribución válida de macronutrientes. Revisa tu perfil.");
        }

        return new DailyNutritionNeeds(
                Math.round(calories),
                Math.round(protein),
                Math.round(carbohydrates),
                Math.round(fats),
                true,
                null
        );
    }

    private DailyNutritionNeeds unavailable(String message) {
        return new DailyNutritionNeeds(0, 0, 0, 0, false, message);
    }

    private String normalize(String value) {
        return Normalizer.normalize(value.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT)
                .replace(' ', '_');
    }
}
