
package org.example.controller;

import org.example.assembler.UserModelAssembler;
import org.example.dto.UserDTO;
import org.example.exception.GlobalExceptionHandler;
import org.example.service.UserService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import({
        UserModelAssembler.class,
        GlobalExceptionHandler.class
})
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    private final LocalDate birthday =
            LocalDate.of(1998, 5, 15);

    private final LocalDateTime createdAt =
            LocalDateTime.of(2026, 11, 29, 12, 0);

    private UserDTO userDTO;

    @BeforeEach
    void setUp() {
        userDTO = new UserDTO(
                1L,
                "Oleg",
                "Grenvolt",
                birthday,
                createdAt
        );
    }

    // 1. Создание пользователя

    @Test
    void createUser_shouldReturnCreatedWithLinks() throws Exception {

        when(userService.createUser(any(UserDTO.class)))
                .thenReturn(userDTO);

        mockMvc.perform(post("/api/v1/users")
                        .accept(MediaTypes.HAL_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "name": "Oleg",
                                    "email": "Grenvolt",
                                    "birthday": "1998-05-15"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Oleg"))
                .andExpect(jsonPath("$.email").value("Grenvolt"))
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.users.href").exists())
                .andExpect(jsonPath("$._links.update.href").exists())
                .andExpect(jsonPath("$._links.delete.href").exists());

        verify(userService).createUser(any(UserDTO.class));
    }

    // 2. Получение всех пользователей

    @Test
    void getAllUsers_shouldReturnCollectionWithLinks() throws Exception {

        when(userService.getAllUsers())
                .thenReturn(List.of(userDTO));

        mockMvc.perform(get("/api/v1/users")
                        .accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.users").isArray())
                .andExpect(jsonPath("$._embedded.users.length()").value(1))
                .andExpect(jsonPath("$._embedded.users[0].name").value("Oleg"))
                .andExpect(jsonPath("$._embedded.users[0].email").value("Grenvolt"))
                .andExpect(jsonPath("$._embedded.users[0]._links.self.href").exists())
                .andExpect(jsonPath("$._links.self.href").exists());

        verify(userService).getAllUsers();
    }

    // 3. Получение пользователя по ID

    @Test
    void getUserInfo_shouldReturnUserWithLinks() throws Exception {

        when(userService.getUserInfo(1L))
                .thenReturn(userDTO);

        mockMvc.perform(get("/api/v1/users/1")
                        .accept(MediaTypes.HAL_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Oleg"))
                .andExpect(jsonPath("$.email").value("Grenvolt"))
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.users.href").exists())
                .andExpect(jsonPath("$._links.update.href").exists())
                .andExpect(jsonPath("$._links.delete.href").exists());

        verify(userService).getUserInfo(1L);
    }

    // 4. Пользователь не найден при поиске

    @Test
    void getUserInfo_shouldReturnNotFound() throws Exception {

        when(userService.getUserInfo(999L))
                .thenThrow(new NoSuchElementException(
                        "Пользователь с ID 999 не найден"
                ));

        mockMvc.perform(get("/api/v1/users/999")
                        .accept(MediaTypes.HAL_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Пользователь с ID 999 не найден"));

        verify(userService).getUserInfo(999L);
    }

    // 5. Обновление пользователя

    @Test
    void updateUser_shouldReturnUpdatedUserWithLinks() throws Exception {

        UserDTO updatedUser = new UserDTO(
                1L,
                "Alex",
                "Smith",
                LocalDate.of(2000, 1, 10),
                createdAt
        );

        when(userService.updateUser(any(UserDTO.class)))
                .thenReturn(updatedUser);

        mockMvc.perform(put("/api/v1/users")
                        .accept(MediaTypes.HAL_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 1,
                                    "name": "Alex",
                                    "email": "Smith",
                                    "birthday": "2000-01-10"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Alex"))
                .andExpect(jsonPath("$.email").value("Smith"))
                .andExpect(jsonPath("$._links.self.href").exists())
                .andExpect(jsonPath("$._links.users.href").exists())
                .andExpect(jsonPath("$._links.update.href").exists())
                .andExpect(jsonPath("$._links.delete.href").exists());

        verify(userService).updateUser(any(UserDTO.class));
    }

    // 6. Пользователь не найден при обновлении

    @Test
    void updateUser_shouldReturnNotFound() throws Exception {

        when(userService.updateUser(any(UserDTO.class)))
                .thenThrow(new NoSuchElementException(
                        "Пользователь с ID 999 не найден"
                ));

        mockMvc.perform(put("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "id": 999,
                                    "name": "Alex",
                                    "email": "Smith",
                                    "birthday": "2000-01-10"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Пользователь с ID 999 не найден"));

        verify(userService).updateUser(any(UserDTO.class));
    }

    // 7. Удаление пользователя

    @Test
    void deleteUser_shouldReturnNoContent() throws Exception {

        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/v1/users/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(userService).deleteUser(1L);
    }

    // 8. Пользователь не найден при удалении

    @Test
    void deleteUser_shouldReturnNotFound() throws Exception {

        doThrow(new NoSuchElementException(
                "Пользователь с ID 999 не найден"
        )).when(userService).deleteUser(999L);

        mockMvc.perform(delete("/api/v1/users/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message")
                        .value("Пользователь с ID 999 не найден"));

        verify(userService).deleteUser(999L);
    }
}
