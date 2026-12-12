package com.foro.users;

import com.foro.users.dto.LoginDto;
import com.foro.users.dto.UserDto;
import com.foro.users.entity.Role;
import com.foro.users.entity.User;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class UserEntityDtoTest {

    @Test
    void shouldExerciseUserAndRoleConstructorsAccessorsAndBuilders() {
        Instant createdAt = Instant.parse("2025-03-04T05:06:07Z");
        Role role = new Role();
        role.setId(2L);
        role.setNombre("ADMIN");
        assertEquals(2L, role.getId());
        assertEquals("ADMIN", role.getNombre());

        Role builtRole = Role.builder().id(3L).nombre("USER").build();
        assertEquals(3L, builtRole.getId());
        assertEquals("USER", builtRole.getNombre());
        assertNotNull(new Role(4L, "GUEST"));

        User user = new User();
        user.setId(1L);
        user.setNombre("Test User");
        user.setEmail("test@example.com");
        user.setPassword("password123");
        user.setRole(role);
        user.setActivo(false);
        user.setFechaCreacion(createdAt);
        assertEquals(1L, user.getId());
        assertEquals("Test User", user.getNombre());
        assertEquals("test@example.com", user.getEmail());
        assertEquals("password123", user.getPassword());
        assertSame(role, user.getRole());
        assertFalse(user.isActivo());
        assertEquals(createdAt, user.getFechaCreacion());

        User builtUser = User.builder()
                .id(5L)
                .nombre("Builder User")
                .email("builder@example.com")
                .password("builder123")
                .role(builtRole)
                .fechaCreacion(createdAt)
                .build();
        assertEquals(5L, builtUser.getId());
        assertTrue(builtUser.isActivo());
        assertEquals(createdAt, builtUser.getFechaCreacion());
        assertNotNull(new User(6L, "All Args", "all@example.com", "password123",
                builtRole, false, createdAt));
    }

    @Test
    void shouldExerciseUserDtoAndLoginDtoBuildersAndRecordMethods() {
        UserDto dto = UserDto.builder()
                .id(7L)
                .nombre("DTO User")
                .email("dto@example.com")
                .password("password123")
                .role("MEMBER")
                .activo(true)
                .build();
        assertEquals(7L, dto.id());
        assertEquals("DTO User", dto.nombre());
        assertEquals("dto@example.com", dto.email());
        assertEquals("password123", dto.password());
        assertEquals("MEMBER", dto.role());
        assertTrue(dto.activo());
        assertEquals(dto, new UserDto(7L, "DTO User", "dto@example.com",
                "password123", "MEMBER", true));
        assertEquals(dto.hashCode(), dto.hashCode());
        assertTrue(dto.toString().contains("dto@example.com"));

        LoginDto login = LoginDto.builder()
                .email("dto@example.com")
                .password("password123")
                .build();
        assertEquals("dto@example.com", login.email());
        assertEquals("password123", login.password());
        assertEquals(login, new LoginDto("dto@example.com", "password123"));
        assertEquals(login.hashCode(), login.hashCode());
        assertTrue(login.toString().contains("dto@example.com"));

        assertNull(UserDto.builder().build().id());
        assertNull(LoginDto.builder().build().email());
    }
}
