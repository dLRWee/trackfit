package io.dlrwee.trackfit.workingset.controller;

import io.dlrwee.trackfit.workingset.dto.CreateWorkingSetRequest;
import io.dlrwee.trackfit.workingset.dto.UpdateWorkingSetRequest;
import io.dlrwee.trackfit.workingset.dto.WorkingSetResponse;
import io.dlrwee.trackfit.workingset.service.WorkingSetService;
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
@RequestMapping(path = "/api/v1/working-sets")
public class WorkingSetController {

    private final WorkingSetService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkingSetResponse createWorkingSet(@Valid @RequestBody CreateWorkingSetRequest request) {
        return service.createWorkingSet(request);
    }

    @GetMapping
    public List<WorkingSetResponse> getAllWorkingSets(
            @SortDefault(sort = "created", direction = Sort.Direction.DESC) Sort sort
    ) {
        return service.getAllWorkingSets(sort);
    }

    @GetMapping(path = "/{id}")
    public WorkingSetResponse getWorkingSet(@PathVariable UUID id) {
        return service.getWorkingSet(id);
    }

    @PutMapping(path = "/{id}")
    public WorkingSetResponse updateWorkingSet(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateWorkingSetRequest request
    ) {
        return service.updateWorkingSet(id, request);
    }

    @DeleteMapping(path = "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteWorkingSet(@PathVariable UUID id) {
        service.deleteWorkingSet(id);
    }
}
