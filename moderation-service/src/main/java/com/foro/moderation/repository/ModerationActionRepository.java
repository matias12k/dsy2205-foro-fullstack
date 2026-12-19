package com.foro.moderation.repository;

import com.foro.moderation.entity.ModerationAction;
import com.foro.moderation.entity.ModerationAction.TargetType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ModerationActionRepository extends JpaRepository<ModerationAction, Long> {
    List<ModerationAction> findByActiveTrueOrderByCreatedAtDesc();

    List<ModerationAction> findByTargetTypeAndTargetIdAndActiveTrue(TargetType targetType, Long targetId);

    boolean existsByTargetTypeAndTargetIdAndActiveTrue(TargetType targetType, Long targetId);
}
