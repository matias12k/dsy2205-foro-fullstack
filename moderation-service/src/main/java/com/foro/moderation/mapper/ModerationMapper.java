package com.foro.moderation.mapper;

import com.foro.moderation.dto.ModerationDtos.ModerationActionResponse;
import com.foro.moderation.entity.ModerationAction;

public class ModerationMapper {
    private ModerationMapper() {
    }

    public static ModerationActionResponse toResponse(ModerationAction action) {
        return new ModerationActionResponse(
                action.getId(),
                action.getTargetType(),
                action.getTargetId(),
                action.getAdminUsername(),
                action.getReason(),
                action.isActive(),
                action.getCreatedAt());
    }
}
