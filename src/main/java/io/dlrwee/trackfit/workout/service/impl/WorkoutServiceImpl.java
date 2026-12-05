package io.dlrwee.trackfit.workout.service.impl;

import io.dlrwee.trackfit.workingset.repository.WorkingSetRepository;
import io.dlrwee.trackfit.workout.dto.CreateWorkoutRequest;
import io.dlrwee.trackfit.workout.dto.UpdateWorkoutRequest;
import io.dlrwee.trackfit.workout.dto.WorkoutResponse;
import io.dlrwee.trackfit.workout.entity.Workout;
import io.dlrwee.trackfit.workout.exception.WorkoutNotFoundException;
import io.dlrwee.trackfit.workout.mapper.WorkoutMapper;
import io.dlrwee.trackfit.workout.repository.WorkoutRepository;
import io.dlrwee.trackfit.workout.service.WorkoutService;
import io.dlrwee.trackfit.workouttype.entity.WorkoutType;
import io.dlrwee.trackfit.workouttype.exception.WorkoutTypeNotFoundException;
import io.dlrwee.trackfit.workouttype.repository.WorkoutTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkoutServiceImpl implements WorkoutService {

    private final WorkoutRepository repository;
    private final WorkoutMapper mapper;

    private final WorkoutTypeRepository workoutTypeRepository;
    private final WorkingSetRepository workingSetRepository;

    @Override
    @Transactional
    public WorkoutResponse createWorkout(CreateWorkoutRequest request) {
        WorkoutType workoutType = getWorkoutType(request.workoutTypeId());
        Workout created = mapper.fromDto(request, workoutType);
        Workout saved = repository.saveAndFlush(created);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkoutResponse> getAllWorkouts(Sort sort) {
        return repository.findAll(sort).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WorkoutResponse getWorkout(UUID id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new WorkoutNotFoundException(id));
    }

    @Override
    @Transactional
    public WorkoutResponse updateWorkout(UUID id, UpdateWorkoutRequest request) {
        Workout workout = repository.findById(id).orElseThrow(() -> new WorkoutNotFoundException(id));
        WorkoutType workoutType = getWorkoutType(request.workoutTypeId());
        mapper.updateEntity(workout, request, workoutType);
        Workout saved = repository.saveAndFlush(workout);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public void deleteWorkout(UUID id) {
        if (!repository.existsById(id)) {
            throw new WorkoutNotFoundException(id);
        }

        workingSetRepository.deleteAllByWorkoutId(id);
        repository.deleteById(id);
    }

    private WorkoutType getWorkoutType(UUID id) {
        return workoutTypeRepository.findById(id).orElseThrow(() -> new WorkoutTypeNotFoundException(id));
    }
}
