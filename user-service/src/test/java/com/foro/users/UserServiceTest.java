package com.foro.users;

import com.foro.users.dto.LoginDto;
import com.foro.users.dto.UserDto;
import com.foro.users.entity.Role;
import com.foro.users.entity.User;
import com.foro.users.repository.RoleRepository;
import com.foro.users.repository.UserRepository;
import com.foro.users.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldListUsersAndReturnAnEmptyListWhenRepositoryIsEmpty() {
        when(userRepository.findAll()).thenReturn(List.of(userWithRole()));

        List<UserDto> result = userService.findAll();

        assertEquals(1, result.size());
        assertEquals("test@example.com", result.get(0).email());
        assertEquals("USER", result.get(0).role());

        when(userRepository.findAll()).thenReturn(List.of());
        assertTrue(userService.findAll().isEmpty());
        verify(userRepository, times(2)).findAll();
    }

    @Test
    void shouldFindUserByIdAndThrowWhenItDoesNotExist() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(userWithRole()));
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        UserDto result = userService.findById(1L);

        assertEquals(1L, result.id());
        assertEquals("test@example.com", result.email());
        assertThrows(NoSuchElementException.class, () -> userService.findById(99L));
        verify(userRepository).findById(1L);
        verify(userRepository).findById(99L);
    }

    @Test
    void shouldCreateUserAndDefaultActiveToTrueWhenNotProvided() {
        Role role = role("USER");
        UserDto input = userDto(null, "New User", "new@example.com", "password123", "USER", null);
        when(roleRepository.findByNombre("USER")).thenReturn(Optional.of(role));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserDto result = userService.create(input);

        ArgumentCaptor<User> saved = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(saved.capture());
        assertEquals("New User", saved.getValue().getNombre());
        assertEquals("new@example.com", saved.getValue().getEmail());
        assertEquals("password123", saved.getValue().getPassword());
        assertSame(role, saved.getValue().getRole());
        assertTrue(saved.getValue().isActivo());
        assertEquals("new@example.com", result.email());
        assertTrue(result.activo());
        verify(roleRepository).findByNombre("USER");
    }

    @Test
    void shouldCreateInactiveUserWhenRequestedAndFailForUnknownRole() {
        Role role = role("MEMBER");
        UserDto inactive = userDto(null, "Inactive", "inactive@example.com", "password123", "MEMBER", false);
        when(roleRepository.findByNombre("MEMBER")).thenReturn(Optional.of(role));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        assertFalse(userService.create(inactive).activo());

        when(roleRepository.findByNombre("UNKNOWN")).thenReturn(Optional.empty());
        UserDto invalid = userDto(null, "Invalid", "invalid@example.com", "password123", "UNKNOWN", true);
        assertThrows(NoSuchElementException.class, () -> userService.create(invalid));
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void shouldUpdateUserFieldsPasswordActivityAndRole() {
        User existing = userWithRole();
        Role newRole = role("ADMIN");
        UserDto update = userDto(1L, "Updated", "updated@example.com", "newpassword", "ADMIN", false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(roleRepository.findByNombre("ADMIN")).thenReturn(Optional.of(newRole));
        when(userRepository.save(existing)).thenReturn(existing);

        UserDto result = userService.update(1L, update);

        assertEquals("Updated", existing.getNombre());
        assertEquals("updated@example.com", existing.getEmail());
        assertEquals("newpassword", existing.getPassword());
        assertSame(newRole, existing.getRole());
        assertFalse(existing.isActivo());
        assertEquals("ADMIN", result.role());
        assertFalse(result.activo());
        verify(userRepository).save(existing);
    }

    @Test
    void shouldKeepExistingValuesForBlankOrMissingOptionalUpdateFields() {
        User existing = userWithRole();
        existing.setActivo(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(existing)).thenReturn(existing);
        UserDto blankPassword = userDto(1L, "Changed", "changed@example.com", "  ", null, null);
        UserDto missingPassword = userDto(1L, "Changed again", "again@example.com", null, null, null);

        userService.update(1L, blankPassword);
        assertEquals("password123", existing.getPassword());
        assertFalse(existing.isActivo());
        assertEquals("USER", existing.getRole().getNombre());

        userService.update(1L, missingPassword);
        assertEquals("password123", existing.getPassword());
        assertFalse(existing.isActivo());
        assertEquals("USER", existing.getRole().getNombre());
        verify(roleRepository, never()).findByNombre(any());
        verify(userRepository, times(2)).save(existing);
    }

    @Test
    void shouldThrowWhenUpdatingMissingUserOrUnknownRole() {
        UserDto update = userDto(1L, "Updated", "updated@example.com", "password123", null, null);
        when(userRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NoSuchElementException.class, () -> userService.update(99L, update));

        User existing = userWithRole();
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(roleRepository.findByNombre("MISSING")).thenReturn(Optional.empty());
        UserDto unknownRole = userDto(1L, "Updated", "updated@example.com", null, "MISSING", null);
        assertThrows(NoSuchElementException.class, () -> userService.update(1L, unknownRole));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldDeleteUserById() {
        userService.delete(12L);

        verify(userRepository).deleteById(12L);
    }

    @Test
    void shouldLoginWithValidCredentials() {
        User user = userWithRole();
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));

        UserDto result = userService.login(new LoginDto("test@example.com", "password123"));

        assertEquals(1L, result.id());
        assertEquals("test@example.com", result.email());
        verify(userRepository).findByEmail("test@example.com");
    }

    @Test
    void shouldRejectMissingInactiveAndWrongPasswordLogins() {
        User inactive = userWithRole();
        inactive.setActivo(false);
        User active = userWithRole();
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("inactive@example.com")).thenReturn(Optional.of(inactive));
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(active));

        assertThrows(NoSuchElementException.class,
                () -> userService.login(new LoginDto("missing@example.com", "password123")));
        assertThrows(NoSuchElementException.class,
                () -> userService.login(new LoginDto("inactive@example.com", "password123")));
        assertThrows(NoSuchElementException.class,
                () -> userService.login(new LoginDto("test@example.com", "wrong-password")));
    }

    private UserDto userDto(Long id, String nombre, String email, String password, String role, Boolean activo) {
        return UserDto.builder()
                .id(id)
                .nombre(nombre)
                .email(email)
                .password(password)
                .role(role)
                .activo(activo)
                .build();
    }

    private Role role(String nombre) {
        return Role.builder().id(1L).nombre(nombre).build();
    }

    private User userWithRole() {
        return User.builder()
                .id(1L)
                .nombre("Test User")
                .email("test@example.com")
                .password("password123")
                .role(role("USER"))
                .activo(true)
                .build();
    }
}
