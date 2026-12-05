package io.dlrwee.trackfit.workout.service;

import io.dlrwee.trackfit.workout.dto.CreateWorkoutRequest;
import io.dlrwee.trackfit.workout.dto.UpdateWorkoutRequest;
import io.dlrwee.trackfit.workout.dto.WorkoutResponse;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.UUID;

public interface WorkoutService {

    WorkoutResponse createWorkout(CreateWorkoutRequest request);
    List<WorkoutResponse> getAllWorkouts(Sort sort);
    WorkoutResponse getWorkout(UUID id);
    WorkoutResponse updateWorkout(UUID id, UpdateWorkoutRequest request);
    void deleteWorkout(UUID id);
}
