package com.foro.moderation.controller;

import com.foro.moderation.dto.ModerationDtos.BanRequest;
import com.foro.moderation.dto.ModerationDtos.ModerationActionResponse;
import com.foro.moderation.entity.ModerationAction.TargetType;
import com.foro.moderation.service.ModerationService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/moderation")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Validated
public class ModerationController {
    private final ModerationService service;

    @GetMapping("/bans")
    public List<ModerationActionResponse> listActiveBans() {
        return service.listActiveBans();
    }

    @GetMapping("/status")
    public boolean isBanned(
            @RequestParam TargetType targetType,
            @RequestParam @Positive Long targetId) {
        return service.isBanned(targetType, targetId);
    }

    @PostMapping("/ban")
    public ModerationActionResponse banTarget(@Valid @RequestBody BanRequest request) {
        return service.banTarget(request);
    }

    @PostMapping("/unban")
    public List<ModerationActionResponse> unbanTarget(
            @RequestParam TargetType targetType,
            @RequestParam @Positive Long targetId) {
        return service.unbanTarget(targetType, targetId);
    }
}
