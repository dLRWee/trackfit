package io.dlrwee.trackfit.targetmuscle.service.impl;

import io.dlrwee.trackfit.exercise.repository.ExerciseRepository;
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

    private final ExerciseRepository exerciseRepository;

    @Override
    @Transactional
    public TargetMuscleResponse createTargetMuscle(CreateTargetMuscleRequest request) {
        TargetMuscle created = mapper.fromDto(request);
        TargetMuscle saved = repository.saveAndFlush(created);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TargetMuscleResponse> getAllTargetMuscles(Sort sort) {
        return repository.findAll(sort).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TargetMuscleResponse getTargetMuscle(UUID id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new TargetMuscleNotFoundException(id));
    }

    @Override
    @Transactional
    public TargetMuscleResponse updateTargetMuscle(UUID id, UpdateTargetMuscleRequest request) {
        TargetMuscle targetMuscle = repository.findById(id).orElseThrow(() -> new TargetMuscleNotFoundException(id));
        mapper.updateEntity(targetMuscle, request);
        TargetMuscle saved = repository.saveAndFlush(targetMuscle);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public void deleteTargetMuscle(UUID id) {
        if (!repository.existsById(id)) {
            throw new TargetMuscleNotFoundException(id);
        }

        if (exerciseRepository.existsByTargetMuscleId(id)) {
            throw new TargetMuscleInUseException(id);
        }

        repository.deleteById(id);
    }
}
