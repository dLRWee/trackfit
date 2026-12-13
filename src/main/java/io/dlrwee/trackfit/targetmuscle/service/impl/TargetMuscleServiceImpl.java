package io.dlrwee.trackfit.targetmuscle.service.impl;

import io.dlrwee.trackfit.exercise.repository.ExerciseRepository;
import io.dlrwee.trackfit.security.CurrentUser;
import io.dlrwee.trackfit.targetmuscle.dto.CreateTargetMuscleRequest;
import io.dlrwee.trackfit.targetmuscle.dto.TargetMuscleResponse;
import io.dlrwee.trackfit.targetmuscle.dto.UpdateTargetMuscleRequest;
import io.dlrwee.trackfit.targetmuscle.entity.TargetMuscle;
import io.dlrwee.trackfit.targetmuscle.exception.TargetMuscleInUseException;
import io.dlrwee.trackfit.targetmuscle.exception.TargetMuscleNotFoundException;
import io.dlrwee.trackfit.targetmuscle.mapper.TargetMuscleMapper;
import io.dlrwee.trackfit.targetmuscle.repository.TargetMuscleRepository;
import io.dlrwee.trackfit.targetmuscle.service.TargetMuscleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TargetMuscleServiceImpl implements TargetMuscleService {

    private final TargetMuscleRepository repository;
    private final TargetMuscleMapper mapper;
    private final CurrentUser currentUser;

    private final ExerciseRepository exerciseRepository;

    @Override
    @Transactional
    public TargetMuscleResponse createTargetMuscle(CreateTargetMuscleRequest request) {
        TargetMuscle created = mapper.fromDto(request, currentUser.entity());
        TargetMuscle saved = repository.saveAndFlush(created);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TargetMuscleResponse> getAllTargetMuscles(Sort sort) {
        return repository.findAllByOwnerId(currentUser.id(), sort).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TargetMuscleResponse getTargetMuscle(UUID id) {
        return repository.findByIdAndOwnerId(id, currentUser.id())
                .map(mapper::toDto)
                .orElseThrow(() -> new TargetMuscleNotFoundException(id));
    }

    @Override
    @Transactional
    public TargetMuscleResponse updateTargetMuscle(UUID id, UpdateTargetMuscleRequest request) {
        UUID ownerId = currentUser.id();
        TargetMuscle targetMuscle = repository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new TargetMuscleNotFoundException(id));
        mapper.updateEntity(targetMuscle, request);
        TargetMuscle saved = repository.saveAndFlush(targetMuscle);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public void deleteTargetMuscle(UUID id) {
        UUID ownerId = currentUser.id();

        if (!repository.existsByIdAndOwnerId(id, ownerId)) {
            throw new TargetMuscleNotFoundException(id);
        }

        if (exerciseRepository.existsByTargetMuscleIdAndOwnerId(id, ownerId)) {
            throw new TargetMuscleInUseException(id);
        }

        repository.deleteById(id);
    }
}
