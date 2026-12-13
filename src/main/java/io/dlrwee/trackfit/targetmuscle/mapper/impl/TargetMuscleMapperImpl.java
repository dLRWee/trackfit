package io.dlrwee.trackfit.targetmuscle.mapper.impl;

import io.dlrwee.trackfit.targetmuscle.dto.CreateTargetMuscleRequest;
import io.dlrwee.trackfit.targetmuscle.dto.TargetMuscleResponse;
import io.dlrwee.trackfit.targetmuscle.dto.UpdateTargetMuscleRequest;
import io.dlrwee.trackfit.targetmuscle.entity.TargetMuscle;
import io.dlrwee.trackfit.targetmuscle.mapper.TargetMuscleMapper;
import io.dlrwee.trackfit.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class TargetMuscleMapperImpl implements TargetMuscleMapper {

    @Override
    public TargetMuscle fromDto(CreateTargetMuscleRequest request, User owner) {
        return TargetMuscle.builder()
                .title(request.title())
                .owner(owner)
                .build();
    }

    @Override
    public TargetMuscleResponse toDto(TargetMuscle targetMuscle) {
        return TargetMuscleResponse.builder()
                .id(targetMuscle.getId())
                .title(targetMuscle.getTitle())
                .updated(targetMuscle.getUpdated())
                .created(targetMuscle.getCreated())
                .build();
    }

    @Override
    public void updateEntity(TargetMuscle targetMuscle, UpdateTargetMuscleRequest request) {
        targetMuscle.setTitle(request.title());
    }
}
