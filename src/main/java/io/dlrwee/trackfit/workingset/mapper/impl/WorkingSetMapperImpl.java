package io.dlrwee.trackfit.workingset.mapper.impl;

import io.dlrwee.trackfit.exercise.entity.Exercise;
import io.dlrwee.trackfit.user.entity.User;
import io.dlrwee.trackfit.workingset.dto.CreateWorkingSetRequest;
import io.dlrwee.trackfit.workingset.dto.UpdateWorkingSetRequest;
import io.dlrwee.trackfit.workingset.dto.WorkingSetResponse;
import io.dlrwee.trackfit.workingset.entity.WorkingSet;
import io.dlrwee.trackfit.workingset.mapper.WorkingSetMapper;
import io.dlrwee.trackfit.workout.entity.Workout;
import org.springframework.stereotype.Component;

@Component
public class WorkingSetMapperImpl implements WorkingSetMapper {

    @Override
    public WorkingSet fromDto(CreateWorkingSetRequest request, User owner, Workout workout, Exercise exercise) {
        return WorkingSet.builder()
                .weightKg(request.weightKg())
                .repetitions(request.repetitions())
                .workout(workout)
                .exercise(exercise)
                .owner(owner)
                .build();
    }

    @Override
    public WorkingSetResponse toDto(WorkingSet workingSet) {
        return WorkingSetResponse.builder()
                .id(workingSet.getId())
                .weightKg(workingSet.getWeightKg())
                .repetitions(workingSet.getRepetitions())
                .workoutId(workingSet.getWorkout().getId())
                .exerciseId(workingSet.getExercise().getId())
                .updated(workingSet.getUpdated())
                .created(workingSet.getCreated())
                .build();
    }

    @Override
    public void updateEntity(WorkingSet workingSet, UpdateWorkingSetRequest request, Workout workout, Exercise exercise) {
        workingSet.setWeightKg(request.weightKg());
        workingSet.setRepetitions(request.repetitions());
        workingSet.setWorkout(workout);
        workingSet.setExercise(exercise);
    }
}
