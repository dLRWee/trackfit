package io.dlrwee.trackfit.workingset.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.UUID;

public record UpdateWorkingSetRequest(

        @NotNull
        @PositiveOrZero
        Double weightKg,

        @NotNull
        @Positive
        Integer repetitions,

        @NotNull
        UUID workoutId,

        @NotNull
        UUID exerciseId
) { }
