package io.dlrwee.trackfit.workout.dto;

import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public record CreateWorkoutRequest(

        @NotNull
        Instant dateTime,

        @NotNull
        UUID workoutTypeId
) { }
