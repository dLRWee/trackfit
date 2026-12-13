package io.dlrwee.trackfit.workouttype.mapper.impl;

import io.dlrwee.trackfit.user.entity.User;
import io.dlrwee.trackfit.workouttype.dto.CreateWorkoutTypeRequest;
import io.dlrwee.trackfit.workouttype.dto.UpdateWorkoutTypeRequest;
import io.dlrwee.trackfit.workouttype.dto.WorkoutTypeResponse;
import io.dlrwee.trackfit.workouttype.entity.WorkoutType;
import io.dlrwee.trackfit.workouttype.mapper.WorkoutTypeMapper;
import org.springframework.stereotype.Component;

@Component
public class WorkoutTypeMapperImpl implements WorkoutTypeMapper {

    @Override
    public WorkoutType fromDto(CreateWorkoutTypeRequest request, User owner) {
        return WorkoutType.builder()
                .title(request.title())
                .owner(owner)
                .build();
    }

    @Override
    public WorkoutTypeResponse toDto(WorkoutType workoutType) {
        return WorkoutTypeResponse.builder()
                .id(workoutType.getId())
                .title(workoutType.getTitle())
                .updated(workoutType.getUpdated())
                .created(workoutType.getCreated())
                .build();
    }

    @Override
    public void updateEntity(WorkoutType workoutType, UpdateWorkoutTypeRequest request) {
        workoutType.setTitle(request.title());
    }
}
