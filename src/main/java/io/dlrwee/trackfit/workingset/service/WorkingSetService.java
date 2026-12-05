package io.dlrwee.trackfit.workingset.service;

import io.dlrwee.trackfit.workingset.dto.CreateWorkingSetRequest;
import io.dlrwee.trackfit.workingset.dto.UpdateWorkingSetRequest;
import io.dlrwee.trackfit.workingset.dto.WorkingSetResponse;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.UUID;

public interface WorkingSetService {

    WorkingSetResponse createWorkingSet(CreateWorkingSetRequest request);
    List<WorkingSetResponse> getAllWorkingSets(Sort sort);
    WorkingSetResponse getWorkingSet(UUID id);
    WorkingSetResponse updateWorkingSet(UUID id, UpdateWorkingSetRequest request);
    void deleteWorkingSet(UUID id);
}
