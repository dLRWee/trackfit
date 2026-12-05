package io.dlrwee.trackfit.workouttype.controller;

import io.dlrwee.trackfit.workouttype.dto.CreateWorkoutTypeRequest;
import io.dlrwee.trackfit.workouttype.dto.UpdateWorkoutTypeRequest;
import io.dlrwee.trackfit.workouttype.dto.WorkoutTypeResponse;
import io.dlrwee.trackfit.workouttype.service.WorkoutTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.SortDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/v1/workout-types")
public class WorkoutTypeController {

    private final WorkoutTypeService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkoutTypeResponse createWorkoutType(@Valid @RequestBody CreateWorkoutTypeRequest request) {
        return service.createWorkoutType(request);
    }

    @GetMapping
    public List<WorkoutTypeResponse> getAllWorkoutTypes(
            @SortDefault(sort = "created", direction = Sort.Direction.DESC) Sort sort
    ) {
        return service.getAllWorkoutTypes(sort);
    }

    @GetMapping(path = "/{id}")
    public WorkoutTypeResponse getWorkoutType(@PathVariable UUID id) {
        return service.getWorkoutType(id);
    }

    @PutMapping(path = "/{id}")
    public WorkoutTypeResponse updateWorkoutType(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateWorkoutTypeRequest request
    ) {
        return service.updateWorkoutType(id, request);
    }

    @DeleteMapping(path = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteWorkoutType(@PathVariable UUID id) {
        service.deleteWorkoutType(id);
    }
}
