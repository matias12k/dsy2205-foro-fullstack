package com.foro.moderation.dto;

import com.foro.moderation.entity.ModerationAction.TargetType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public class ModerationDtos {
    public record BanRequest(
            @NotNull TargetType targetType,
            @NotNull @Positive Long targetId,
            @NotBlank @Size(max = 100) String adminUsername,
            @NotBlank @Size(max = 1000) String reason) {
    }

    public record ModerationActionResponse(
            Long id,
            TargetType targetType,
            Long targetId,
            String adminUsername,
            String reason,
            boolean active,
            Instant createdAt) {
    }
}
