package io.dlrwee.trackfit.exercise.mapper;

import io.dlrwee.trackfit.exercise.dto.CreateExerciseRequest;
import io.dlrwee.trackfit.exercise.dto.ExerciseResponse;
import io.dlrwee.trackfit.exercise.dto.UpdateExerciseRequest;
import io.dlrwee.trackfit.exercise.entity.Exercise;
import io.dlrwee.trackfit.targetmuscle.entity.TargetMuscle;
import io.dlrwee.trackfit.user.entity.User;

public interface ExerciseMapper {

    Exercise fromDto(CreateExerciseRequest request, User owner, TargetMuscle targetMuscle);
    ExerciseResponse toDto(Exercise exercise);
    void updateEntity(Exercise exercise, UpdateExerciseRequest request, TargetMuscle targetMuscle);
}
