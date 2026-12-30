package com.nutritrack.nutriTrack.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

import com.nutritrack.nutriTrack.model.WeightRecord;
import com.nutritrack.nutriTrack.repository.WeightRecordRepository;

@Service
public class WeightRecordService {

    private final WeightRecordRepository repository;

    public WeightRecordService(WeightRecordRepository repository) {
        this.repository = repository;
    }

    public List<WeightRecord> findAll() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(WeightRecord::date))
                .toList();
    }

    public WeightRecord register(BigDecimal weight) {

        if (weight == null ||
                weight.compareTo(BigDecimal.ZERO) <= 0 ||
                weight.compareTo(BigDecimal.valueOf(1000)) > 0) {

            throw new IllegalArgumentException(
                    "Introduce un peso válido entre 0 y 1000 kg."
            );
        }

        LocalDate today = LocalDate.now();

        if (repository.existsByDate(today)) {
            throw new IllegalStateException(
                    "Ya registraste tu peso el día de hoy."
            );
        }

        WeightRecord record = new WeightRecord(
                null,
                weight.setScale(2, java.math.RoundingMode.HALF_UP),
                today
        );

        return repository.save(record);
    }
}
