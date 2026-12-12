package com.foro.users;

import com.foro.users.dto.UserDto;
import com.foro.users.entity.Role;
import com.foro.users.entity.User;
import com.foro.users.mapper.UserMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserMapperTest {

    @Test
    void shouldMapUserToDtoWithoutExposingPassword() {
        Role role = Role.builder().nombre("USER").build();
        User user = User.builder()
                .id(1L)
                .nombre("Test User")
                .email("test@example.com")
                .password("password123")
                .role(role)
                .activo(true)
                .build();

        assertNotNull(new UserMapper());
        UserDto dto = UserMapper.toDto(user);

        assertEquals(1L, dto.id());
        assertEquals("Test User", dto.nombre());
        assertEquals("test@example.com", dto.email());
        assertEquals("USER", dto.role());
        assertTrue(dto.activo());
        assertNull(dto.password());
    }

    @Test
    void shouldMapInactiveUser() {
        User user = User.builder()
                .id(2L)
                .nombre("Inactive")
                .email("inactive@example.com")
                .password("password123")
                .role(Role.builder().nombre("MEMBER").build())
                .activo(false)
                .build();

        UserDto dto = UserMapper.toDto(user);

        assertEquals(2L, dto.id());
        assertEquals("MEMBER", dto.role());
        assertFalse(dto.activo());
    }

    @Test
    void shouldFailForNullUserOrMissingRole() {
        assertThrows(NullPointerException.class, () -> UserMapper.toDto(null));
        User userWithoutRole = User.builder().build();
        assertThrows(NullPointerException.class, () -> UserMapper.toDto(userWithoutRole));
    }
}