package io.dlrwee.trackfit.workout.dto;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public record UpdateWorkoutRequest(

        @NotNull
        Instant dateTime,

        @NotNull
        UUID workoutTypeId
) { }
