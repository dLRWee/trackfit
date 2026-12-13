package io.dlrwee.trackfit.workingset.mapper;

import io.dlrwee.trackfit.exercise.entity.Exercise;
import io.dlrwee.trackfit.user.entity.User;
import io.dlrwee.trackfit.workingset.dto.CreateWorkingSetRequest;
import io.dlrwee.trackfit.workingset.dto.UpdateWorkingSetRequest;
import io.dlrwee.trackfit.workingset.dto.WorkingSetResponse;
import io.dlrwee.trackfit.workingset.entity.WorkingSet;
import io.dlrwee.trackfit.workout.entity.Workout;

public interface WorkingSetMapper {

    WorkingSet fromDto(CreateWorkingSetRequest request, User owner, Workout workout, Exercise exercise);
    WorkingSetResponse toDto(WorkingSet workingSet);
    void updateEntity(WorkingSet workingSet, UpdateWorkingSetRequest request, Workout workout, Exercise exercise);
}
