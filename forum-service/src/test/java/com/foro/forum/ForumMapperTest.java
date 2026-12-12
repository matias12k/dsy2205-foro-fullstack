package com.foro.forum;

import com.foro.forum.dto.Dtos.CategoryDto;
import com.foro.forum.dto.Dtos.CommentDto;
import com.foro.forum.dto.Dtos.TopicDto;
import com.foro.forum.dto.Dtos;
import com.foro.forum.entity.Category;
import com.foro.forum.entity.Comment;
import com.foro.forum.entity.Topic;
import com.foro.forum.mapper.ForumMapper;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ForumMapperTest {

    @Test
    void shouldMapCategoryCommentAndTopicIncludingComments() {
        Category category = Category.builder()
                .id(4L)
                .nombre("General")
                .descripcion("General discussion")
                .build();
        Topic topic = Topic.builder()
                .id(9L)
                .titulo("Topic title")
                .contenido("Topic body")
                .category(category)
                .usuarioId(21L)
                .oculto(true)
                .comments(List.of(Comment.builder()
                        .id(12L)
                        .contenido("Comment body")
                        .usuarioId(33L)
                        .oculto(true)
                        .build()))
                .build();

        CategoryDto categoryDto = ForumMapper.toCategory(category);
        TopicDto topicDto = ForumMapper.toTopic(topic);

        assertEquals(new CategoryDto(4L, "General", "General discussion"), categoryDto);
        assertEquals(9L, topicDto.id());
        assertEquals("Topic title", topicDto.titulo());
        assertEquals("Topic body", topicDto.contenido());
        assertEquals(4L, topicDto.categoriaId());
        assertEquals(21L, topicDto.usuarioId());
        assertTrue(topicDto.oculto());
        assertEquals("General", topicDto.categoriaNombre());
        assertEquals(new CommentDto(12L, "Comment body", 33L, true), topicDto.comentarios().get(0));
    }

    @Test
    void shouldMapCommentsAndEmptyTopicComments() {
        Category category = Category.builder().id(1L).nombre("Help").build();
        Comment comment = Comment.builder()
                .id(2L)
                .contenido("Question")
                .usuarioId(3L)
                .build();
        Topic topic = Topic.builder()
                .id(4L)
                .titulo("Question title")
                .contenido("Question details")
                .category(category)
                .usuarioId(5L)
                .build();

        assertEquals(new CommentDto(2L, "Question", 3L, false), ForumMapper.toComment(comment));
        assertNotNull(topic.getComments());
        assertTrue(ForumMapper.toTopic(topic).comentarios().isEmpty());
        assertFalse(ForumMapper.toTopic(topic).oculto());
    }

    @Test
    void shouldExerciseEntityConstructorsAccessorsAndBuilders() {
        Instant now = Instant.parse("2025-01-02T03:04:05Z");
        Category category = new Category();
        category.setId(1L);
        category.setNombre("News");
        category.setDescripcion("Latest news");
        assertEquals(1L, category.getId());
        assertEquals("News", category.getNombre());
        assertEquals("Latest news", category.getDescripcion());
        Category builtCategory = Category.builder()
                .id(1L).nombre("News").descripcion("Latest news").build();
        assertEquals(1L, builtCategory.getId());
        assertEquals("News", builtCategory.getNombre());
        assertEquals("Latest news", builtCategory.getDescripcion());

        Topic topic = new Topic();
        topic.setId(2L);
        topic.setTitulo("Title");
        topic.setContenido("Content");
        topic.setCategory(category);
        topic.setUsuarioId(3L);
        topic.setOculto(true);
        topic.setFechaCreacion(now);
        topic.setComments(new ArrayList<>());
        assertEquals(2L, topic.getId());
        assertEquals("Title", topic.getTitulo());
        assertEquals("Content", topic.getContenido());
        assertSame(category, topic.getCategory());
        assertEquals(3L, topic.getUsuarioId());
        assertTrue(topic.isOculto());
        assertEquals(now, topic.getFechaCreacion());
        assertNotNull(topic.getComments());
        assertFalse(Topic.builder().build().isOculto());

        Comment comment = new Comment();
        comment.setId(4L);
        comment.setContenido("Text");
        comment.setTopic(topic);
        comment.setUsuarioId(5L);
        comment.setOculto(true);
        comment.setFechaCreacion(now);
        assertEquals(4L, comment.getId());
        assertEquals("Text", comment.getContenido());
        assertSame(topic, comment.getTopic());
        assertEquals(5L, comment.getUsuarioId());
        assertTrue(comment.isOculto());
        assertEquals(now, comment.getFechaCreacion());
        assertFalse(Comment.builder().build().isOculto());

        assertNotNull(new Category(6L, "Other", null));
        assertNotNull(new Topic(7L, "Another", "Body", category, 8L, false, now, List.of()));
        assertNotNull(new Comment(9L, "More", topic, 10L, false, now));
    }

    @Test
    void shouldExerciseDtoRecordAccessorsAndValueMethods() {
        assertNotNull(new Dtos());
        assertNotNull(new ForumMapper());
        CategoryDto category = new CategoryDto(1L, "General", null);
        CommentDto comment = new CommentDto(2L, "Text", 3L, false);
        TopicDto topic = new TopicDto(4L, "Title", "Content", 1L, 3L, false, "General", List.of(comment));

        assertNull(category.descripcion());
        assertEquals("General", category.nombre());
        assertEquals("Text", comment.contenido());
        assertEquals(3L, comment.usuarioId());
        assertFalse(comment.oculto());
        assertEquals(List.of(comment), topic.comentarios());
        assertEquals(topic, new TopicDto(4L, "Title", "Content", 1L, 3L, false, "General", List.of(comment)));
        assertEquals(topic.hashCode(), topic.hashCode());
        assertTrue(topic.toString().contains("Title"));
    }
}
