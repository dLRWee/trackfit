package io.dlrwee.trackfit.workouttype.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record WorkoutTypeResponse(

        UUID id,
        String title,
        Instant updated,
        Instant created
) { }
