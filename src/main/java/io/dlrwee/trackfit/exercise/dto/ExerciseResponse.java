package io.dlrwee.trackfit.exercise.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record ExerciseResponse(

        UUID id,
        String title,
        UUID targetMuscleId,
        Instant updated,
        Instant created
) { }
