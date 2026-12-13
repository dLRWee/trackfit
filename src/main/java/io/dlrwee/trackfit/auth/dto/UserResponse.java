package io.dlrwee.trackfit.auth.dto;

import lombok.Builder;

import java.time.Instant;
import java.util.UUID;

@Builder
public record UserResponse(

        UUID id,
        String username,
        Instant created
) { }
