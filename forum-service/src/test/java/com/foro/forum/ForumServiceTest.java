package com.foro.forum;

import com.foro.forum.dto.Dtos.CategoryDto;
import com.foro.forum.dto.Dtos.CommentDto;
import com.foro.forum.dto.Dtos.TopicDto;
import com.foro.forum.entity.Category;
import com.foro.forum.entity.Comment;
import com.foro.forum.entity.Topic;
import com.foro.forum.mapper.ForumMapper;
import com.foro.forum.repository.Repositories.CategoryRepository;
import com.foro.forum.repository.Repositories.CommentRepository;
import com.foro.forum.repository.Repositories.TopicRepository;
import com.foro.forum.service.ForumService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ForumServiceTest {

    @Mock
    private TopicRepository topics;
    @Mock
    private CommentRepository comments;
    @Mock
    private CategoryRepository categories;
    @InjectMocks
    private ForumService service;

    @Test
    void shouldReturnCategoriesTopicsAndFilteredTopics() {
        Category category = category();
        Topic topic = topic(category);
        CategoryDto categoryDto = new CategoryDto(1L, "General", "General discussion");
        TopicDto topicDto = topicDto();

        when(categories.findAll()).thenReturn(List.of(category));
        when(topics.findAll()).thenReturn(List.of(topic));
        when(topics.findByCategoryId(1L)).thenReturn(List.of(topic));
        when(topics.findByTituloContainingIgnoreCase("java")).thenReturn(List.of(topic));

        try (MockedStatic<ForumMapper> mapper = mockStatic(ForumMapper.class)) {
            mapper.when(() -> ForumMapper.toCategory(category)).thenReturn(categoryDto);
            mapper.when(() -> ForumMapper.toTopic(topic)).thenReturn(topicDto);

            assertEquals(List.of(categoryDto), service.categories());
            assertEquals(List.of(topicDto), service.topics());
            assertEquals(List.of(topicDto), service.byCategory(1L));
            assertEquals(List.of(topicDto), service.search("java"));
        }

        when(categories.findAll()).thenReturn(List.of());
        when(topics.findAll()).thenReturn(List.of());
        when(topics.findByCategoryId(2L)).thenReturn(List.of());
        when(topics.findByTituloContainingIgnoreCase("missing")).thenReturn(List.of());
        assertTrue(service.categories().isEmpty());
        assertTrue(service.topics().isEmpty());
        assertTrue(service.byCategory(2L).isEmpty());
        assertTrue(service.search("missing").isEmpty());
        verify(topics).findByCategoryId(1L);
        verify(topics).findByTituloContainingIgnoreCase("java");
    }

    @Test
    void shouldFindTopicAndThrowWhenItDoesNotExist() {
        Topic topic = topic(category());
        when(topics.findById(7L)).thenReturn(Optional.of(topic));

        try (MockedStatic<ForumMapper> mapper = mockStatic(ForumMapper.class)) {
            mapper.when(() -> ForumMapper.toTopic(topic)).thenReturn(topicDto());
            assertEquals(topicDto(), service.topic(7L));
        }

        when(topics.findById(99L)).thenReturn(Optional.empty());
        assertThrows(java.util.NoSuchElementException.class, () -> service.topic(99L));
        verify(topics).findById(7L);
    }

    @Test
    void shouldCreateTopicAndThrowWhenCategoryDoesNotExist() {
        Category category = category();
        TopicDto input = topicDto();
        TopicDto output = topicDto();
        when(categories.findById(1L)).thenReturn(Optional.of(category));
        when(topics.save(any(Topic.class))).thenAnswer(invocation -> invocation.getArgument(0));

        try (MockedStatic<ForumMapper> mapper = mockStatic(ForumMapper.class)) {
            mapper.when(() -> ForumMapper.toTopic(any(Topic.class))).thenReturn(output);
            assertEquals(output, service.create(input));
        }

        org.mockito.ArgumentCaptor<Topic> saved = org.mockito.ArgumentCaptor.forClass(Topic.class);
        verify(topics).save(saved.capture());
        assertEquals(input.titulo(), saved.getValue().getTitulo());
        assertEquals(input.contenido(), saved.getValue().getContenido());
        assertSame(category, saved.getValue().getCategory());
        assertEquals(input.usuarioId(), saved.getValue().getUsuarioId());
        assertFalse(saved.getValue().isOculto());

        when(categories.findById(90L)).thenReturn(Optional.empty());
        TopicDto missingCategory = new TopicDto(null, "Title", "Body", 90L, 4L, false, null, null);
        assertThrows(java.util.NoSuchElementException.class, () -> service.create(missingCategory));
    }

    @Test
    void shouldUpdateDeleteAndModerateTopics() {
        Topic topic = topic(category());
        when(topics.findById(7L)).thenReturn(Optional.of(topic));
        when(topics.save(topic)).thenReturn(topic);
        TopicDto changed = new TopicDto(7L, "Changed", "New body", 1L, 3L, false, "General", List.of());

        try (MockedStatic<ForumMapper> mapper = mockStatic(ForumMapper.class)) {
            mapper.when(() -> ForumMapper.toTopic(topic)).thenReturn(changed);
            assertEquals(changed, service.update(7L, changed));
            assertEquals(changed, service.moderateTopic(7L, true));
        }

        assertEquals("Changed", topic.getTitulo());
        assertEquals("New body", topic.getContenido());
        assertTrue(topic.isOculto());
        service.delete(7L);
        verify(topics, times(2)).save(topic);
        verify(topics).deleteById(7L);

        when(topics.findById(88L)).thenReturn(Optional.empty());
        assertThrows(java.util.NoSuchElementException.class, () -> service.update(88L, changed));
        assertThrows(java.util.NoSuchElementException.class, () -> service.moderateTopic(88L, true));
    }

    @Test
    void shouldAddUpdateDeleteAndModerateComments() {
        Topic topic = topic(category());
        Comment comment = Comment.builder().id(6L).contenido("Original").topic(topic).usuarioId(5L).build();
        CommentDto input = new CommentDto(null, "Updated comment", 5L, false);
        CommentDto output = new CommentDto(6L, "Updated comment", 5L, true);
        when(topics.findById(7L)).thenReturn(Optional.of(topic));
        when(comments.save(any(Comment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(comments.findById(6L)).thenReturn(Optional.of(comment));
        when(comments.save(comment)).thenReturn(comment);

        try (MockedStatic<ForumMapper> mapper = mockStatic(ForumMapper.class)) {
            mapper.when(() -> ForumMapper.toComment(any(Comment.class))).thenReturn(output);
            assertEquals(output, service.addComment(7L, input));
            assertEquals(output, service.updateComment(6L, input));
            assertEquals(output, service.moderateComment(6L, true));
        }

        assertEquals("Updated comment", comment.getContenido());
        assertTrue(comment.isOculto());
        service.deleteComment(6L);
        verify(comments, times(3)).save(any(Comment.class));
        verify(comments).deleteById(6L);

        when(topics.findById(77L)).thenReturn(Optional.empty());
        when(comments.findById(66L)).thenReturn(Optional.empty());
        assertThrows(java.util.NoSuchElementException.class, () -> service.addComment(77L, input));
        assertThrows(java.util.NoSuchElementException.class, () -> service.updateComment(66L, input));
        assertThrows(java.util.NoSuchElementException.class, () -> service.moderateComment(66L, true));
    }

    private Category category() {
        return Category.builder().id(1L).nombre("General").descripcion("General discussion").build();
    }

    private Topic topic(Category category) {
        return Topic.builder()
                .id(7L)
                .titulo("Topic")
                .contenido("Body")
                .category(category)
                .usuarioId(3L)
                .build();
    }

    private TopicDto topicDto() {
        return new TopicDto(7L, "Topic", "Body", 1L, 3L, false, "General", List.of());
    }
}
