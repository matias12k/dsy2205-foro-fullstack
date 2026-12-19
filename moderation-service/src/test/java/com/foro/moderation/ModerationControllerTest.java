package com.foro.moderation;

import com.foro.moderation.controller.ModerationController;
import com.foro.moderation.dto.ModerationDtos.BanRequest;
import com.foro.moderation.dto.ModerationDtos.ModerationActionResponse;
import com.foro.moderation.entity.ModerationAction.TargetType;
import com.foro.moderation.service.ModerationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModerationControllerTest {
    @Mock
    private ModerationService service;

    private ModerationController controller;

    @BeforeEach
    void setUp() {
        controller = new ModerationController(service);
    }

    @Test
    void shouldDelegateBanListingAndStatusChecks() {
        ModerationActionResponse response = response(true);
        when(service.listActiveBans()).thenReturn(List.of(response));
        when(service.isBanned(TargetType.COMMENT, 9L)).thenReturn(true);
        when(service.isBanned(TargetType.TOPIC, 10L)).thenReturn(false);

        assertEquals(List.of(response), controller.listActiveBans());
        assertTrue(controller.isBanned(TargetType.COMMENT, 9L));
        assertFalse(controller.isBanned(TargetType.TOPIC, 10L));

        verify(service).listActiveBans();
        verify(service).isBanned(TargetType.COMMENT, 9L);
        verify(service).isBanned(TargetType.TOPIC, 10L);
    }

    @Test
    void shouldDelegateBanAndUnbanRequests() {
        BanRequest request = new BanRequest(TargetType.COMMENT, 9L, "admin", "Abuse");
        ModerationActionResponse active = response(true);
        ModerationActionResponse inactive = response(false);
        when(service.banTarget(request)).thenReturn(active);
        when(service.unbanTarget(TargetType.COMMENT, 9L)).thenReturn(List.of(inactive));

        assertEquals(active, controller.banTarget(request));
        assertEquals(List.of(inactive), controller.unbanTarget(TargetType.COMMENT, 9L));

        verify(service).banTarget(request);
        verify(service).unbanTarget(TargetType.COMMENT, 9L);
    }

    private ModerationActionResponse response(boolean active) {
        return new ModerationActionResponse(
                1L, TargetType.COMMENT, 9L, "admin", "Abuse", active,
                Instant.parse("2024-01-01T00:00:00Z"));
    }
}
