package io.dlrwee.trackfit.exercise.service.impl;

import io.dlrwee.trackfit.exercise.dto.CreateExerciseRequest;
import io.dlrwee.trackfit.exercise.dto.ExerciseResponse;
import io.dlrwee.trackfit.exercise.dto.UpdateExerciseRequest;
import io.dlrwee.trackfit.exercise.entity.Exercise;
import io.dlrwee.trackfit.exercise.exception.ExerciseInUseException;
import io.dlrwee.trackfit.exercise.exception.ExerciseNotFoundException;
import io.dlrwee.trackfit.exercise.mapper.ExerciseMapper;
import io.dlrwee.trackfit.exercise.repository.ExerciseRepository;
import io.dlrwee.trackfit.exercise.service.ExerciseService;
import io.dlrwee.trackfit.security.CurrentUser;
import io.dlrwee.trackfit.targetmuscle.entity.TargetMuscle;
import io.dlrwee.trackfit.targetmuscle.exception.TargetMuscleNotFoundException;
import io.dlrwee.trackfit.targetmuscle.repository.TargetMuscleRepository;
import io.dlrwee.trackfit.workingset.repository.WorkingSetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ExerciseServiceImpl implements ExerciseService {

    private final ExerciseRepository repository;
    private final ExerciseMapper mapper;
    private final CurrentUser currentUser;

    private final TargetMuscleRepository targetMuscleRepository;
    private final WorkingSetRepository workingSetRepository;

    @Override
    @Transactional
    public ExerciseResponse createExercise(CreateExerciseRequest request) {
        TargetMuscle targetMuscle = getTargetMuscle(request.targetMuscleId());
        Exercise created = mapper.fromDto(request, currentUser.entity(), targetMuscle);
        Exercise saved = repository.saveAndFlush(created);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExerciseResponse> getAllExercises(Sort sort) {
        return repository.findAllByOwnerId(currentUser.id(), sort).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ExerciseResponse getExercise(UUID id) {
        return repository.findByIdAndOwnerId(id, currentUser.id())
                .map(mapper::toDto)
                .orElseThrow(() -> new ExerciseNotFoundException(id));
    }

    @Override
    @Transactional
    public ExerciseResponse updateExercise(UUID id, UpdateExerciseRequest request) {
        UUID ownerId = currentUser.id();
        Exercise exercise = repository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new ExerciseNotFoundException(id));
        TargetMuscle targetMuscle = getTargetMuscle(request.targetMuscleId());
        mapper.updateEntity(exercise, request, targetMuscle);
        Exercise saved = repository.saveAndFlush(exercise);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public void deleteExercise(UUID id) {
        UUID ownerId = currentUser.id();

        if (!repository.existsByIdAndOwnerId(id, ownerId)) {
            throw new ExerciseNotFoundException(id);
        }

        if (workingSetRepository.existsByExerciseIdAndOwnerId(id, ownerId)) {
            throw new ExerciseInUseException(id);
        }

        repository.deleteById(id);
    }

    private TargetMuscle getTargetMuscle(UUID id) {
        return targetMuscleRepository.findByIdAndOwnerId(id, currentUser.id())
                .orElseThrow(() -> new TargetMuscleNotFoundException(id));
    }
}
