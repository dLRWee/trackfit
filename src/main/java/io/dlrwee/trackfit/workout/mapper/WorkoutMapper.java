package io.dlrwee.trackfit.workout.mapper;

import io.dlrwee.trackfit.user.entity.User;
import io.dlrwee.trackfit.workout.dto.CreateWorkoutRequest;
import io.dlrwee.trackfit.workout.dto.UpdateWorkoutRequest;
import io.dlrwee.trackfit.workout.dto.WorkoutResponse;
import io.dlrwee.trackfit.workout.entity.Workout;
import io.dlrwee.trackfit.workouttype.entity.WorkoutType;

public interface WorkoutMapper {

    Workout fromDto(CreateWorkoutRequest request, User owner, WorkoutType workoutType);
    WorkoutResponse toDto(Workout workout);
    void updateEntity(Workout workout, UpdateWorkoutRequest request, WorkoutType workoutType);
}
