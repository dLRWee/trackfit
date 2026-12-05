package io.dlrwee.trackfit.targetmuscle.mapper;

import io.dlrwee.trackfit.targetmuscle.dto.CreateTargetMuscleRequest;
import io.dlrwee.trackfit.targetmuscle.dto.TargetMuscleResponse;
import io.dlrwee.trackfit.targetmuscle.dto.UpdateTargetMuscleRequest;
import io.dlrwee.trackfit.targetmuscle.entity.TargetMuscle;

public interface TargetMuscleMapper {

    TargetMuscle fromDto(CreateTargetMuscleRequest request);
    TargetMuscleResponse toDto(TargetMuscle targetMuscle);
    void updateEntity(TargetMuscle targetMuscle, UpdateTargetMuscleRequest request);
}
