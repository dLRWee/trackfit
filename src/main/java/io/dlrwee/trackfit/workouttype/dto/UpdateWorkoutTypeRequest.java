package io.dlrwee.trackfit.workouttype.dto;

import io.dlrwee.trackfit.workouttype.entity.WorkoutType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateWorkoutTypeRequest(

        @NotBlank
        @Size(max = WorkoutType.TITLE_MAX_LENGTH)
        String title
) {

    public UpdateWorkoutTypeRequest {
        if (title != null) {
            title = title.trim();
        }
    }
}
