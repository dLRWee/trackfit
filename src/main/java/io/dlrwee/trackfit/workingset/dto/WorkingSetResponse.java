package io.dlrwee.trackfit.workingset.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record WorkingSetResponse(

        UUID id,
        Double weightKg,
        Integer repetitions,
        UUID workoutId,
        UUID exerciseId,
        Instant updated,
        Instant created
) { }
