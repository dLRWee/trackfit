package io.dlrwee.trackfit.workouttype.dto;

import io.dlrwee.trackfit.workouttype.entity.WorkoutType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateWorkoutTypeRequest(

        @NotBlank
        @Size(max = WorkoutType.TITLE_MAX_LENGTH)
        String title
) {

    public CreateWorkoutTypeRequest {
        if (title != null) {
            title = title.trim();
        }
    }
}
