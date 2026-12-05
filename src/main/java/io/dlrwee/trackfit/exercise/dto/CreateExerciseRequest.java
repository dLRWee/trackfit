package io.dlrwee.trackfit.exercise.dto;

import io.dlrwee.trackfit.exercise.entity.Exercise;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateExerciseRequest(

        @NotBlank
        @Size(max = Exercise.TITLE_MAX_LENGTH)
        String title,

        @NotNull
        UUID targetMuscleId
) {

    public CreateExerciseRequest {
        if (title != null) {
            title = title.trim();
        }
    }
}
