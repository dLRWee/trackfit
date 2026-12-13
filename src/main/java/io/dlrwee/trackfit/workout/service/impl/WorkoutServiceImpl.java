package io.dlrwee.trackfit.workout.service.impl;

import io.dlrwee.trackfit.security.CurrentUser;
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
    private final CurrentUser currentUser;

    private final WorkoutTypeRepository workoutTypeRepository;
    private final WorkingSetRepository workingSetRepository;

    @Override
    @Transactional
    public WorkoutResponse createWorkout(CreateWorkoutRequest request) {
        WorkoutType workoutType = getWorkoutType(request.workoutTypeId());
        Workout created = mapper.fromDto(request, currentUser.entity(), workoutType);
        Workout saved = repository.saveAndFlush(created);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkoutResponse> getAllWorkouts(Sort sort) {
        return repository.findAllByOwnerId(currentUser.id(), sort).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WorkoutResponse getWorkout(UUID id) {
        return repository.findByIdAndOwnerId(id, currentUser.id())
                .map(mapper::toDto)
                .orElseThrow(() -> new WorkoutNotFoundException(id));
    }

    @Override
    @Transactional
    public WorkoutResponse updateWorkout(UUID id, UpdateWorkoutRequest request) {
        Workout workout = repository.findByIdAndOwnerId(id, currentUser.id())
                .orElseThrow(() -> new WorkoutNotFoundException(id));
        WorkoutType workoutType = getWorkoutType(request.workoutTypeId());
        mapper.updateEntity(workout, request, workoutType);
        Workout saved = repository.saveAndFlush(workout);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public void deleteWorkout(UUID id) {
        UUID ownerId = currentUser.id();

        if (!repository.existsByIdAndOwnerId(id, ownerId)) {
            throw new WorkoutNotFoundException(id);
        }

        workingSetRepository.deleteAllByWorkoutIdAndOwnerId(id, ownerId);
        repository.deleteById(id);
    }

    private WorkoutType getWorkoutType(UUID id) {
        return workoutTypeRepository.findByIdAndOwnerId(id, currentUser.id())
                .orElseThrow(() -> new WorkoutTypeNotFoundException(id));
    }
}
