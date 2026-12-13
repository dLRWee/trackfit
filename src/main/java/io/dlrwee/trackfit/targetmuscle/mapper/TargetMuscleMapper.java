package io.dlrwee.trackfit.targetmuscle.mapper;

import io.dlrwee.trackfit.targetmuscle.dto.CreateTargetMuscleRequest;
import io.dlrwee.trackfit.targetmuscle.dto.TargetMuscleResponse;
import io.dlrwee.trackfit.targetmuscle.dto.UpdateTargetMuscleRequest;
import io.dlrwee.trackfit.targetmuscle.entity.TargetMuscle;
import io.dlrwee.trackfit.user.entity.User;

public interface TargetMuscleMapper {

    TargetMuscle fromDto(CreateTargetMuscleRequest request, User owner);
    TargetMuscleResponse toDto(TargetMuscle targetMuscle);
    void updateEntity(TargetMuscle targetMuscle, UpdateTargetMuscleRequest request);
}
