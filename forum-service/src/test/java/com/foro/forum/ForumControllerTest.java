package com.foro.forum;

import com.foro.forum.controller.ForumController;
import com.foro.forum.dto.Dtos.CategoryDto;
import com.foro.forum.dto.Dtos.CommentDto;
import com.foro.forum.dto.Dtos.TopicDto;
import com.foro.forum.service.ForumService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ForumControllerTest {

    @Mock
    private ForumService service;
    private ForumController controller;

    @BeforeEach
    void setUp() {
        controller = new ForumController(service);
    }

    @Test
    void shouldDelegateCategoryAndTopicReads() {
        CategoryDto category = new CategoryDto(1L, "General", "Description");
        TopicDto topic = topicDto();
        when(service.categories()).thenReturn(List.of(category));
        when(service.topics()).thenReturn(List.of(topic));
        when(service.search("spring")).thenReturn(List.of(topic));
        when(service.topic(12L)).thenReturn(topic);
        when(service.byCategory(4L)).thenReturn(List.of(topic));

        assertEquals(List.of(category), controller.categories());
        assertEquals(List.of(topic), controller.topics(null));
        assertEquals(List.of(topic), controller.topics("spring"));
        assertEquals(topic, controller.topic(12L));
        assertEquals(List.of(topic), controller.byCategory(4L));

        verify(service).search("spring");
        verify(service).topic(12L);
        verify(service).byCategory(4L);
    }

    @Test
    void shouldDelegateTopicMutationsWithCorrectIdsAndPayloads() {
        TopicDto topic = topicDto();
        when(service.create(topic)).thenReturn(topic);
        when(service.update(8L, topic)).thenReturn(topic);
        when(service.moderateTopic(8L, true)).thenReturn(topic);

        assertEquals(topic, controller.create(topic));
        assertEquals(topic, controller.update(8L, topic));
        assertEquals(topic, controller.moderateTopic(8L, true));

        controller.delete(8L);
        verify(service).create(topic);
        verify(service).update(8L, topic);
        verify(service).moderateTopic(8L, true);
        verify(service).delete(8L);
    }

    @Test
    void shouldDelegateCommentMutationsWithCorrectIdsAndPayloads() {
        CommentDto comment = new CommentDto(5L, "Comment", 3L, false);
        when(service.addComment(8L, comment)).thenReturn(comment);
        when(service.updateComment(5L, comment)).thenReturn(comment);
        when(service.moderateComment(5L, true)).thenReturn(comment);

        assertEquals(comment, controller.addComment(8L, comment));
        assertEquals(comment, controller.updateComment(5L, comment));
        assertEquals(comment, controller.moderateComment(5L, true));

        controller.deleteComment(5L);
        verify(service).addComment(8L, comment);
        verify(service).updateComment(5L, comment);
        verify(service).moderateComment(5L, true);
        verify(service).deleteComment(5L);
    }

    @Test
    void shouldPropagateNotFoundErrorsFromService() {
        when(service.topic(404L)).thenThrow(new java.util.NoSuchElementException());
        assertThrows(java.util.NoSuchElementException.class, () -> controller.topic(404L));
        verify(service).topic(404L);
    }

    private TopicDto topicDto() {
        return new TopicDto(12L, "Topic", "Body", 4L, 3L, false, "General", List.of());
    }
}
