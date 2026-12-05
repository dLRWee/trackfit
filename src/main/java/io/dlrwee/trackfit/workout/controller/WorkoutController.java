package io.dlrwee.trackfit.workout.controller;

import io.dlrwee.trackfit.workout.dto.CreateWorkoutRequest;
import io.dlrwee.trackfit.workout.dto.UpdateWorkoutRequest;
import io.dlrwee.trackfit.workout.dto.WorkoutResponse;
import io.dlrwee.trackfit.workout.service.WorkoutService;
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
@RequestMapping(path = "/api/v1/workouts")
public class WorkoutController {

    private final WorkoutService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkoutResponse createWorkout(@Valid @RequestBody CreateWorkoutRequest request) {
        return service.createWorkout(request);
    }

    @GetMapping
    public List<WorkoutResponse> getAllWorkouts(
            @SortDefault(sort = "created", direction = Sort.Direction.DESC) Sort sort
    ) {
        return service.getAllWorkouts(sort);
    }

    @GetMapping(path = "/{id}")
    public WorkoutResponse getWorkout(@PathVariable UUID id) {
        return service.getWorkout(id);
    }

    @PutMapping(path = "/{id}")
    public WorkoutResponse updateWorkout(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateWorkoutRequest request
    ) {
        return service.updateWorkout(id, request);
    }

    @DeleteMapping(path = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteWorkout(@PathVariable UUID id) {
        service.deleteWorkout(id);
    }
}
