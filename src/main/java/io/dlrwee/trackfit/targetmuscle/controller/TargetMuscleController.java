package io.dlrwee.trackfit.targetmuscle.controller;

import io.dlrwee.trackfit.targetmuscle.dto.CreateTargetMuscleRequest;
import io.dlrwee.trackfit.targetmuscle.dto.TargetMuscleResponse;
import io.dlrwee.trackfit.targetmuscle.dto.UpdateTargetMuscleRequest;
import io.dlrwee.trackfit.targetmuscle.service.TargetMuscleService;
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
@RequestMapping(path = "/api/v1/target-muscles")
public class TargetMuscleController {

    private final TargetMuscleService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TargetMuscleResponse createTargetMuscle(@Valid @RequestBody CreateTargetMuscleRequest request) {
        return service.createTargetMuscle(request);
    }

    @GetMapping
    public List<TargetMuscleResponse> getAllTargetMuscles(
            @SortDefault(sort = "created", direction = Sort.Direction.DESC) Sort sort
    ) {
        return service.getAllTargetMuscles(sort);
    }

    @GetMapping(path = "/{id}")
    public TargetMuscleResponse getTargetMuscle(@PathVariable UUID id) {
        return service.getTargetMuscle(id);
    }

    @PutMapping(path = "/{id}")
    public TargetMuscleResponse updateTargetMuscle(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTargetMuscleRequest request
    ) {
        return service.updateTargetMuscle(id, request);
    }

    @DeleteMapping(path = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTargetMuscle(@PathVariable UUID id) {
        service.deleteTargetMuscle(id);
    }
}
