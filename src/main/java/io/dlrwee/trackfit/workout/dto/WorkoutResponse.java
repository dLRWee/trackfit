package io.dlrwee.trackfit.workout.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record WorkoutResponse(

        UUID id,
        Instant dateTime,
        UUID workoutTypeId,
        Instant updated,
        Instant created
) { }
