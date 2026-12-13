package io.dlrwee.trackfit.workouttype.service.impl;

import io.dlrwee.trackfit.security.CurrentUser;
import io.dlrwee.trackfit.workout.repository.WorkoutRepository;
import io.dlrwee.trackfit.workouttype.dto.CreateWorkoutTypeRequest;
import io.dlrwee.trackfit.workouttype.dto.UpdateWorkoutTypeRequest;
import io.dlrwee.trackfit.workouttype.dto.WorkoutTypeResponse;
import io.dlrwee.trackfit.workouttype.entity.WorkoutType;
import io.dlrwee.trackfit.workouttype.exception.WorkoutTypeInUseException;
import io.dlrwee.trackfit.workouttype.exception.WorkoutTypeNotFoundException;
import io.dlrwee.trackfit.workouttype.mapper.WorkoutTypeMapper;
import io.dlrwee.trackfit.workouttype.repository.WorkoutTypeRepository;
import io.dlrwee.trackfit.workouttype.service.WorkoutTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WorkoutTypeServiceImpl implements WorkoutTypeService {

    private final WorkoutTypeRepository repository;
    private final WorkoutTypeMapper mapper;
    private final CurrentUser currentUser;

    private final WorkoutRepository workoutRepository;

    @Override
    @Transactional
    public WorkoutTypeResponse createWorkoutType(CreateWorkoutTypeRequest request) {
        WorkoutType created = mapper.fromDto(request, currentUser.entity());
        WorkoutType saved = repository.saveAndFlush(created);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkoutTypeResponse> getAllWorkoutTypes(Sort sort) {
        return repository.findAllByOwnerId(currentUser.id(), sort).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WorkoutTypeResponse getWorkoutType(UUID id) {
        return repository.findByIdAndOwnerId(id, currentUser.id())
                .map(mapper::toDto)
                .orElseThrow(() -> new WorkoutTypeNotFoundException(id));
    }

    @Override
    @Transactional
    public WorkoutTypeResponse updateWorkoutType(UUID id, UpdateWorkoutTypeRequest request) {
        UUID ownerId = currentUser.id();
        WorkoutType workoutType = repository.findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new WorkoutTypeNotFoundException(id));
        mapper.updateEntity(workoutType, request);
        WorkoutType saved = repository.saveAndFlush(workoutType);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public void deleteWorkoutType(UUID id) {
        UUID ownerId = currentUser.id();

        if (!repository.existsByIdAndOwnerId(id, ownerId)) {
            throw new WorkoutTypeNotFoundException(id);
        }

        if (workoutRepository.existsByWorkoutTypeIdAndOwnerId(id, ownerId)) {
            throw new WorkoutTypeInUseException(id);
        }

        repository.deleteById(id);
    }
}
