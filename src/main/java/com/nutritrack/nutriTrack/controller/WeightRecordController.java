
package com.nutritrack.nutriTrack.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.nutritrack.nutriTrack.model.WeightRecord;
import com.nutritrack.nutriTrack.service.WeightRecordService;

@RestController
@RequestMapping("/api/progreso")
public class WeightRecordController {

    private final WeightRecordService weightRecordService;

    public WeightRecordController(WeightRecordService weightRecordService) {
        this.weightRecordService = weightRecordService;
    }

    @GetMapping
    public List<WeightRecord> getRecords() {
        return weightRecordService.findAll();
    }

    @PostMapping
    public ResponseEntity<?> registerWeight(
            @RequestBody Map<String, Object> data) {

        Object value = data.get("peso");

        if (!(value instanceof Number number)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Introduce un peso válido."));
        }

        try {
            BigDecimal weight = new BigDecimal(number.toString());

            WeightRecord saved = weightRecordService.register(weight);

            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                    "mensaje", "Peso registrado correctamente.",
                    "id", saved.id().toString(),
                    "peso", saved.weight(),
                    "fecha", saved.date().toString()
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));

        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
