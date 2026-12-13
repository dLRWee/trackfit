package io.dlrwee.trackfit.workouttype.mapper;

import io.dlrwee.trackfit.user.entity.User;
import io.dlrwee.trackfit.workouttype.dto.CreateWorkoutTypeRequest;
import io.dlrwee.trackfit.workouttype.dto.UpdateWorkoutTypeRequest;
import io.dlrwee.trackfit.workouttype.dto.WorkoutTypeResponse;
import io.dlrwee.trackfit.workouttype.entity.WorkoutType;

public interface WorkoutTypeMapper {

    WorkoutType fromDto(CreateWorkoutTypeRequest request, User owner);
    WorkoutTypeResponse toDto(WorkoutType workoutType);
    void updateEntity(WorkoutType workoutType, UpdateWorkoutTypeRequest request);
}
