package io.dlrwee.trackfit.exercise.mapper.impl;

import io.dlrwee.trackfit.exercise.dto.CreateExerciseRequest;
import io.dlrwee.trackfit.exercise.dto.ExerciseResponse;
import io.dlrwee.trackfit.exercise.dto.UpdateExerciseRequest;
import io.dlrwee.trackfit.exercise.entity.Exercise;
import io.dlrwee.trackfit.exercise.mapper.ExerciseMapper;
import io.dlrwee.trackfit.targetmuscle.entity.TargetMuscle;
import io.dlrwee.trackfit.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class ExerciseMapperImpl implements ExerciseMapper {

    @Override
    public Exercise fromDto(CreateExerciseRequest request, User owner, TargetMuscle targetMuscle) {
        return Exercise.builder()
                .title(request.title())
                .targetMuscle(targetMuscle)
                .owner(owner)
                .build();
    }

    @Override
    public ExerciseResponse toDto(Exercise exercise) {
        return ExerciseResponse.builder()
                .id(exercise.getId())
                .title(exercise.getTitle())
                .targetMuscleId(exercise.getTargetMuscle().getId())
                .updated(exercise.getUpdated())
                .created(exercise.getCreated())
                .build();
    }

    @Override
    public void updateEntity(Exercise exercise, UpdateExerciseRequest request, TargetMuscle targetMuscle) {
        exercise.setTitle(request.title());
        exercise.setTargetMuscle(targetMuscle);
    }
}
