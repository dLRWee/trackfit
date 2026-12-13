package io.dlrwee.trackfit.workingset.service.impl;

import io.dlrwee.trackfit.exercise.entity.Exercise;
import io.dlrwee.trackfit.exercise.exception.ExerciseNotFoundException;
import io.dlrwee.trackfit.exercise.repository.ExerciseRepository;
import io.dlrwee.trackfit.security.CurrentUser;
import io.dlrwee.trackfit.workingset.dto.CreateWorkingSetRequest;
import io.dlrwee.trackfit.workingset.dto.UpdateWorkingSetRequest;
import io.dlrwee.trackfit.workingset.dto.WorkingSetResponse;
import io.dlrwee.trackfit.workingset.entity.WorkingSet;
import io.dlrwee.trackfit.workingset.exception.WorkingSetNotFoundException;
import io.dlrwee.trackfit.workingset.mapper.WorkingSetMapper;
import io.dlrwee.trackfit.workingset.repository.WorkingSetRepository;
import io.dlrwee.trackfit.workingset.service.WorkingSetService;
import io.dlrwee.trackfit.workout.entity.Workout;
import io.dlrwee.trackfit.workout.exception.WorkoutNotFoundException;
import io.dlrwee.trackfit.workout.repository.WorkoutRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkingSetServiceImpl implements WorkingSetService {

    private final WorkingSetRepository repository;
    private final WorkingSetMapper mapper;
    private final CurrentUser currentUser;

    private final WorkoutRepository workoutRepository;
    private final ExerciseRepository exerciseRepository;

    @Override
    @Transactional
    public WorkingSetResponse createWorkingSet(CreateWorkingSetRequest request) {
        Workout workout = getWorkout(request.workoutId());
        Exercise exercise = getExercise(request.exerciseId());
        WorkingSet created = mapper.fromDto(request, currentUser.entity(), workout, exercise);
        WorkingSet saved = repository.saveAndFlush(created);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkingSetResponse> getAllWorkingSets(Sort sort) {
        return repository.findAllByOwnerId(currentUser.id(), sort).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WorkingSetResponse getWorkingSet(UUID id) {
        return repository.findByIdAndOwnerId(id, currentUser.id())
                .map(mapper::toDto)
                .orElseThrow(() -> new WorkingSetNotFoundException(id));
    }

    @Override
    @Transactional
    public WorkingSetResponse updateWorkingSet(UUID id, UpdateWorkingSetRequest request) {
        WorkingSet workingSet = repository.findByIdAndOwnerId(id, currentUser.id())
                .orElseThrow(() -> new WorkingSetNotFoundException(id));
        Workout workout = getWorkout(request.workoutId());
        Exercise exercise = getExercise(request.exerciseId());
        mapper.updateEntity(workingSet, request, workout, exercise);
        WorkingSet saved = repository.saveAndFlush(workingSet);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public void deleteWorkingSet(UUID id) {
        if (!repository.existsByIdAndOwnerId(id, currentUser.id())) {
            throw new WorkingSetNotFoundException(id);
        }

        repository.deleteById(id);
    }

    private Workout getWorkout(UUID id) {
        return workoutRepository.findByIdAndOwnerId(id, currentUser.id())
                .orElseThrow(() -> new WorkoutNotFoundException(id));
    }

    private Exercise getExercise(UUID id) {
        return exerciseRepository.findByIdAndOwnerId(id, currentUser.id())
                .orElseThrow(() -> new ExerciseNotFoundException(id));
    }
}
