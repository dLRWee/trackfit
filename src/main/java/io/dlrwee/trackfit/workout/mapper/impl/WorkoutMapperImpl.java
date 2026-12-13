package io.dlrwee.trackfit.workout.mapper.impl;

import io.dlrwee.trackfit.user.entity.User;
import io.dlrwee.trackfit.workout.dto.CreateWorkoutRequest;
import io.dlrwee.trackfit.workout.dto.UpdateWorkoutRequest;
import io.dlrwee.trackfit.workout.dto.WorkoutResponse;
import io.dlrwee.trackfit.workout.entity.Workout;
import io.dlrwee.trackfit.workout.mapper.WorkoutMapper;
import io.dlrwee.trackfit.workouttype.entity.WorkoutType;
import org.springframework.stereotype.Component;

@Component
public class WorkoutMapperImpl implements WorkoutMapper {

    @Override
    public Workout fromDto(CreateWorkoutRequest request, User owner, WorkoutType workoutType) {
        return Workout.builder()
                .dateTime(request.dateTime())
                .workoutType(workoutType)
                .owner(owner)
                .build();
    }

    @Override
    public WorkoutResponse toDto(Workout workout) {
        return WorkoutResponse.builder()
                .id(workout.getId())
                .dateTime(workout.getDateTime())
                .workoutTypeId(workout.getWorkoutType().getId())
                .updated(workout.getUpdated())
                .created(workout.getCreated())
                .build();
    }

    @Override
    public void updateEntity(Workout workout, UpdateWorkoutRequest request, WorkoutType workoutType) {
        workout.setDateTime(request.dateTime());
        workout.setWorkoutType(workoutType);
    }
}
