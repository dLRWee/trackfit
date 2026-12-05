package io.dlrwee.trackfit.targetmuscle.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record TargetMuscleResponse(

        UUID id,
        String title,
        Instant updated,
        Instant created
) { }
