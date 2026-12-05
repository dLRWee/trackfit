package io.dlrwee.trackfit.exercise.service;

import io.dlrwee.trackfit.exercise.dto.CreateExerciseRequest;
import io.dlrwee.trackfit.exercise.dto.ExerciseResponse;
import io.dlrwee.trackfit.exercise.dto.UpdateExerciseRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.UUID;

public interface ExerciseService {

    ExerciseResponse createExercise(CreateExerciseRequest request);
    List<ExerciseResponse> getAllExercises(Sort sort);
    ExerciseResponse getExercise(UUID id);
    ExerciseResponse updateExercise(UUID id, UpdateExerciseRequest request);
    void deleteExercise(UUID id);
}
