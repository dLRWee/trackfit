package io.dlrwee.trackfit.targetmuscle.dto;

import io.dlrwee.trackfit.targetmuscle.entity.TargetMuscle;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTargetMuscleRequest(

        @NotBlank
        @Size(max = TargetMuscle.TITLE_MAX_LENGTH)
        String title
) {

    public CreateTargetMuscleRequest {
        if (title != null) {
            title = title.trim();
        }
    }
}
