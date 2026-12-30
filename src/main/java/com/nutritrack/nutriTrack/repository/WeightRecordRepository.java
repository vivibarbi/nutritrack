package com.nutritrack.nutriTrack.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.nutritrack.nutriTrack.model.WeightRecord;

public interface WeightRecordRepository {

    List<WeightRecord> findAll();

    boolean existsByDate(LocalDate date);

    WeightRecord save(WeightRecord record);

    void deleteById(UUID id);
}