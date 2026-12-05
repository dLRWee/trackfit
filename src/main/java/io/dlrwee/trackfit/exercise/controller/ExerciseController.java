package io.dlrwee.trackfit.exercise.controller;

import io.dlrwee.trackfit.exercise.dto.CreateExerciseRequest;
import io.dlrwee.trackfit.exercise.dto.ExerciseResponse;
import io.dlrwee.trackfit.exercise.dto.UpdateExerciseRequest;
import io.dlrwee.trackfit.exercise.service.ExerciseService;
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
@RequestMapping(path = "/api/v1/exercises")
public class ExerciseController {

    private final ExerciseService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExerciseResponse createExercise(@Valid @RequestBody CreateExerciseRequest request) {
        return service.createExercise(request);
    }

    @GetMapping
    public List<ExerciseResponse> getAllExercises(
            @SortDefault(sort = "created", direction = Sort.Direction.DESC) Sort sort
    ) {
        return service.getAllExercises(sort);
    }

    @GetMapping(path = "/{id}")
    public ExerciseResponse getExercise(@PathVariable UUID id) {
        return service.getExercise(id);
    }

    @PutMapping(path = "/{id}")
    public ExerciseResponse updateExercise(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateExerciseRequest request
    ) {
        return service.updateExercise(id, request);
    }

    @DeleteMapping(path = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExercise(@PathVariable UUID id) {
        service.deleteExercise(id);
    }
}
