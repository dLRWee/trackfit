package io.dlrwee.trackfit.workouttype.service.impl;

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

    private final WorkoutRepository workoutRepository;

    @Override
    @Transactional
    public WorkoutTypeResponse createWorkoutType(CreateWorkoutTypeRequest request) {
        WorkoutType created = mapper.fromDto(request);
        WorkoutType saved = repository.saveAndFlush(created);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkoutTypeResponse> getAllWorkoutTypes(Sort sort) {
        return repository.findAll(sort).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WorkoutTypeResponse getWorkoutType(UUID id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() -> new WorkoutTypeNotFoundException(id));
    }

    @Override
    @Transactional
    public WorkoutTypeResponse updateWorkoutType(UUID id, UpdateWorkoutTypeRequest request) {
        WorkoutType workoutType = repository.findById(id).orElseThrow(() -> new WorkoutTypeNotFoundException(id));
        mapper.updateEntity(workoutType, request);
        WorkoutType saved = repository.saveAndFlush(workoutType);
        return mapper.toDto(saved);
    }

    @Override
    @Transactional
    public void deleteWorkoutType(UUID id) {
        if (!repository.existsById(id)) {
            throw new WorkoutTypeNotFoundException(id);
        }

        if (workoutRepository.existsByWorkoutTypeId(id)) {
            throw new WorkoutTypeInUseException(id);
        }

        repository.deleteById(id);
    }
}
