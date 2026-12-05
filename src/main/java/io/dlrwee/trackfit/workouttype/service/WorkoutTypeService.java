package io.dlrwee.trackfit.workouttype.service;

import io.dlrwee.trackfit.workouttype.dto.CreateWorkoutTypeRequest;
import io.dlrwee.trackfit.workouttype.dto.UpdateWorkoutTypeRequest;
import io.dlrwee.trackfit.workouttype.dto.WorkoutTypeResponse;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.UUID;

public interface WorkoutTypeService {

    WorkoutTypeResponse createWorkoutType(CreateWorkoutTypeRequest request);
    List<WorkoutTypeResponse> getAllWorkoutTypes(Sort sort);
    WorkoutTypeResponse getWorkoutType(UUID id);
    WorkoutTypeResponse updateWorkoutType(UUID id, UpdateWorkoutTypeRequest request);
    void deleteWorkoutType(UUID id);
}
