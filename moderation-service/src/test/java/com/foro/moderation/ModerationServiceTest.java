package com.foro.moderation;

import com.foro.moderation.dto.ModerationDtos.BanRequest;
import com.foro.moderation.dto.ModerationDtos.ModerationActionResponse;
import com.foro.moderation.entity.ModerationAction;
import com.foro.moderation.entity.ModerationAction.TargetType;
import com.foro.moderation.repository.ModerationActionRepository;
import com.foro.moderation.service.ModerationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModerationServiceTest {
    @Mock
    private ModerationActionRepository repository;

    @InjectMocks
    private ModerationService service;

    @Test
    void shouldCreateActiveBanWithRequestDetails() {
        BanRequest request = new BanRequest(TargetType.TOPIC, 12L, "admin", "Spam");
        when(repository.save(any(ModerationAction.class)))
                .thenAnswer(invocation -> {
                    ModerationAction action = invocation.getArgument(0);
                    action.setId(3L);
                    return action;
                });

        ModerationActionResponse response = service.banTarget(request);

        ArgumentCaptor<ModerationAction> captor = ArgumentCaptor.forClass(ModerationAction.class);
        verify(repository).save(captor.capture());
        ModerationAction saved = captor.getValue();
        assertEquals(TargetType.TOPIC, saved.getTargetType());
        assertEquals(12L, saved.getTargetId());
        assertEquals("admin", saved.getAdminUsername());
        assertEquals("Spam", saved.getReason());
        assertTrue(saved.isActive());
        assertNotNull(saved.getCreatedAt());
        assertEquals(3L, response.id());
        assertTrue(response.active());
    }

    @Test
    void shouldListActiveBansAndCheckTargetStatus() {
        ModerationAction action = action(true);
        when(repository.findByActiveTrueOrderByCreatedAtDesc()).thenReturn(List.of(action));
        when(repository.existsByTargetTypeAndTargetIdAndActiveTrue(TargetType.COMMENT, 9L)).thenReturn(true);
        when(repository.existsByTargetTypeAndTargetIdAndActiveTrue(TargetType.TOPIC, 9L)).thenReturn(false);

        assertEquals(List.of(new ModerationActionResponse(
                1L, TargetType.COMMENT, 9L, "admin", "Abuse", true, action.getCreatedAt())),
                service.listActiveBans());
        assertTrue(service.isBanned(TargetType.COMMENT, 9L));
        assertFalse(service.isBanned(TargetType.TOPIC, 9L));

        when(repository.findByActiveTrueOrderByCreatedAtDesc()).thenReturn(List.of());
        assertTrue(service.listActiveBans().isEmpty());
    }

    @Test
    void shouldUnbanAllActiveActionsAndFailWhenNoBanExists() {
        ModerationAction first = action(true);
        ModerationAction second = ModerationAction.builder()
                .id(2L).targetType(TargetType.COMMENT).targetId(9L)
                .adminUsername("admin").reason("Repeated abuse").active(true)
                .createdAt(Instant.parse("2024-01-02T00:00:00Z")).build();
        when(repository.findByTargetTypeAndTargetIdAndActiveTrue(TargetType.COMMENT, 9L))
                .thenReturn(List.of(first, second));
        when(repository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        List<ModerationActionResponse> responses = service.unbanTarget(TargetType.COMMENT, 9L);

        assertEquals(2, responses.size());
        assertTrue(responses.stream().noneMatch(ModerationActionResponse::active));
        assertFalse(first.isActive());
        assertFalse(second.isActive());
        verify(repository).saveAll(List.of(first, second));

        when(repository.findByTargetTypeAndTargetIdAndActiveTrue(TargetType.TOPIC, 404L))
                .thenReturn(List.of());
        assertThrows(java.util.NoSuchElementException.class,
                () -> service.unbanTarget(TargetType.TOPIC, 404L));
        verify(repository, never()).saveAll(List.of());
    }

    private ModerationAction action(boolean active) {
        return ModerationAction.builder()
                .id(1L)
                .targetType(TargetType.COMMENT)
                .targetId(9L)
                .adminUsername("admin")
                .reason("Abuse")
                .active(active)
                .createdAt(Instant.parse("2024-01-01T00:00:00Z"))
                .build();
    }
}
