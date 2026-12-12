package com.foro.users;

import com.foro.users.controller.UserController;
import com.foro.users.dto.LoginDto;
import com.foro.users.dto.UserDto;
import com.foro.users.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    private UserController userController;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        userController = new UserController(userService);
        mockMvc = standaloneSetup(userController).build();
    }

    @Test
    void shouldDelegateAllControllerMethods() {
        UserDto dto = userDto();
        LoginDto login = new LoginDto("test@example.com", "password123");
        when(userService.findAll()).thenReturn(List.of(dto));
        when(userService.findById(1L)).thenReturn(dto);
        when(userService.create(dto)).thenReturn(dto);
        when(userService.update(1L, dto)).thenReturn(dto);
        when(userService.login(login)).thenReturn(dto);

        assertEquals(List.of(dto), userController.all());
        assertEquals(dto, userController.one(1L));
        assertEquals(dto, userController.create(dto));
        assertEquals(dto, userController.update(1L, dto));
        userController.delete(1L);
        assertEquals(dto, userController.login(login));

        verify(userService).findAll();
        verify(userService).findById(1L);
        verify(userService).create(dto);
        verify(userService).update(1L, dto);
        verify(userService).delete(1L);
        verify(userService).login(login);
    }

    @Test
    void shouldServeHttpReadsAndSuccessfulLogin() throws Exception {
        UserDto dto = userDto();
        when(userService.findAll()).thenReturn(List.of(dto));
        when(userService.findById(1L)).thenReturn(dto);
        when(userService.login(any(LoginDto.class))).thenReturn(dto);

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].email").value("test@example.com"));
        mockMvc.perform(get("/api/usuarios/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Test User"));
        mockMvc.perform(post("/api/usuarios/login")
                        .contentType("application/json")
                        .content("{\"email\":\"test@example.com\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));

        verify(userService).findAll();
        verify(userService).findById(1L);
        verify(userService).login(new LoginDto("test@example.com", "password123"));
    }

    @Test
    void shouldCreateUserOverHttpAndRejectInvalidRequestBody() throws Exception {
        UserDto dto = userDto();
        when(userService.create(any(UserDto.class))).thenReturn(dto);

        mockMvc.perform(post("/api/usuarios")
                        .contentType("application/json")
                        .content("{\"nombre\":\"Test User\",\"email\":\"test@example.com\","
                                + "\"password\":\"password123\",\"role\":\"USER\",\"activo\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("test@example.com"));
        verify(userService).create(argThat(request ->
                "test@example.com".equals(request.email()) && "USER".equals(request.role())));

        reset(userService);
        mockMvc.perform(post("/api/usuarios")
                        .contentType("application/json")
                        .content("{\"nombre\":\"\",\"email\":\"not-an-email\","
                                + "\"password\":\"short\",\"role\":\"\",\"activo\":true}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(userService);
    }

    @Test
    void shouldUpdateAndDeleteUsersOverHttp() throws Exception {
        UserDto dto = userDto();
        when(userService.update(eq(1L), any(UserDto.class))).thenReturn(dto);

        mockMvc.perform(put("/api/usuarios/1")
                        .contentType("application/json")
                        .content("{\"nombre\":\"Test User\",\"email\":\"test@example.com\","
                                + "\"password\":\"password123\",\"role\":\"USER\",\"activo\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
        mockMvc.perform(delete("/api/usuarios/1"))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        verify(userService).update(eq(1L), argThat(request ->
                "test@example.com".equals(request.email())));
        verify(userService).delete(1L);
    }

    @Test
    void shouldPropagateNotFoundErrorsFromService() {
        when(userService.findById(404L)).thenThrow(new NoSuchElementException());

        assertThrows(NoSuchElementException.class, () -> userController.one(404L));

        verify(userService).findById(404L);
    }

    private UserDto userDto() {
        return UserDto.builder()
                .id(1L)
                .nombre("Test User")
                .email("test@example.com")
                .password(null)
                .role("USER")
                .activo(true)
                .build();
    }
}
