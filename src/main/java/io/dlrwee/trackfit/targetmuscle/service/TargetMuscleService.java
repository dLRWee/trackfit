package io.dlrwee.trackfit.targetmuscle.service;

import io.dlrwee.trackfit.targetmuscle.dto.CreateTargetMuscleRequest;
import io.dlrwee.trackfit.targetmuscle.dto.TargetMuscleResponse;
import io.dlrwee.trackfit.targetmuscle.dto.UpdateTargetMuscleRequest;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.UUID;

public interface TargetMuscleService {

    TargetMuscleResponse createTargetMuscle(CreateTargetMuscleRequest request);
    List<TargetMuscleResponse> getAllTargetMuscles(Sort sort);
    TargetMuscleResponse getTargetMuscle(UUID id);
    TargetMuscleResponse updateTargetMuscle(UUID id, UpdateTargetMuscleRequest request);
    void deleteTargetMuscle(UUID id);
}
