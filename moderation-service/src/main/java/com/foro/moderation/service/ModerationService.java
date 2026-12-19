package com.foro.moderation.service;

import com.foro.moderation.dto.ModerationDtos.BanRequest;
import com.foro.moderation.dto.ModerationDtos.ModerationActionResponse;
import com.foro.moderation.entity.ModerationAction;
import com.foro.moderation.entity.ModerationAction.TargetType;
import com.foro.moderation.mapper.ModerationMapper;
import com.foro.moderation.repository.ModerationActionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class ModerationService {
    private final ModerationActionRepository repository;

    public ModerationActionResponse banTarget(BanRequest request) {
        ModerationAction action = ModerationAction.builder()
                .targetType(request.targetType())
                .targetId(request.targetId())
                .adminUsername(request.adminUsername())
                .reason(request.reason())
                .active(true)
                .createdAt(Instant.now())
                .build();
        return ModerationMapper.toResponse(repository.save(action));
    }

    @Transactional
    public List<ModerationActionResponse> unbanTarget(TargetType targetType, Long targetId) {
        List<ModerationAction> activeActions =
                repository.findByTargetTypeAndTargetIdAndActiveTrue(targetType, targetId);
        if (activeActions.isEmpty()) {
            throw new NoSuchElementException("No active ban found for target");
        }
        activeActions.forEach(action -> action.setActive(false));
        return repository.saveAll(activeActions).stream().map(ModerationMapper::toResponse).toList();
    }

    public List<ModerationActionResponse> listActiveBans() {
        return repository.findByActiveTrueOrderByCreatedAtDesc().stream()
                .map(ModerationMapper::toResponse)
                .toList();
    }

    public boolean isBanned(TargetType targetType, Long targetId) {
        return repository.existsByTargetTypeAndTargetIdAndActiveTrue(targetType, targetId);
    }
}
