
package org.example.service;

import org.example.dto.UserDTO;
import org.example.models.User;
import org.example.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private UserDTO userDTO;

    private final LocalDate birthday =
            LocalDate.of(1998, 5, 15);

    private final LocalDateTime createdAt =
            LocalDateTime.of(2026, 11, 29, 12, 0);

    @BeforeEach
    void setUp() {
        user = new User("Oleg", "Grenvolt", birthday);
        user.setId(1L);
        user.setCreatedAt(createdAt);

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
    void createUser_shouldReturnSavedUser() {

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User saved = invocation.getArgument(0);
                    saved.setId(1L);
                    saved.setCreatedAt(createdAt);
                    return saved;
                });

        UserDTO result = userService.createUser(userDTO);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Oleg");
        assertThat(result.getLastName()).isEqualTo("Grenvolt");
        assertThat(result.getBirthday()).isEqualTo(birthday);
        assertThat(result.getCreatedAt()).isEqualTo(createdAt);

        verify(userRepository).save(any(User.class));
    }

    // 2. Получение всех пользователей
    @Test
    void getAllUsers_shouldReturnUserList() {

        when(userRepository.findAll())
                .thenReturn(List.of(user));

        List<UserDTO> result = userService.getAllUsers();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getName()).isEqualTo("Oleg");
        assertThat(result.getFirst().getLastName())
                .isEqualTo("Grenvolt");

        verify(userRepository).findAll();
    }

    // 3. Получение пустого списка
    @Test
    void getAllUsers_shouldReturnEmptyList() {

        when(userRepository.findAll())
                .thenReturn(List.of());

        List<UserDTO> result = userService.getAllUsers();

        assertThat(result).isEmpty();

        verify(userRepository).findAll();
    }

    // 4. Получение пользователя по ID
    @Test
    void getUserInfo_shouldReturnUser() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        UserDTO result = userService.getUserInfo(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Oleg");
        assertThat(result.getLastName()).isEqualTo("Grenvolt");

        verify(userRepository).findById(1L);
    }

    // 5. Пользователь не найден при поиске
    @Test
    void getUserInfo_shouldThrowExceptionWhenUserNotFound() {

        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getUserInfo(999L))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("Пользователь с ID 999 не найден");

        verify(userRepository).findById(999L);
    }

    // 6. Обновление пользователя
    @Test
    void updateUser_shouldUpdateExistingUser() {

        UserDTO updatedDTO = new UserDTO(
                1L,
                "Alex",
                "Smith",
                LocalDate.of(2000, 1, 10),
                createdAt
        );

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserDTO result = userService.updateUser(updatedDTO);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Alex");
        assertThat(result.getLastName()).isEqualTo("Smith");
        assertThat(result.getBirthday())
                .isEqualTo(LocalDate.of(2000, 1, 10));

        verify(userRepository).findById(1L);
        verify(userRepository).save(user);
    }

    // 7. Пользователь не найден при обновлении
    @Test
    void updateUser_shouldThrowExceptionWhenUserNotFound() {

        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        UserDTO missingUser = new UserDTO(
                999L,
                "Alex",
                "Smith",
                birthday,
                null
        );

        assertThatThrownBy(() -> userService.updateUser(missingUser))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("Пользователь с  ID 999 не найден");

        verify(userRepository).findById(999L);
        verify(userRepository, never()).save(any(User.class));
    }

    // 8. Удаление пользователя
    @Test
    void deleteUser_shouldDeleteExistingUser() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userRepository).findById(1L);
        verify(userRepository).delete(user);
    }

    // 9. Пользователь не найден при удалении
    @Test
    void deleteUser_shouldThrowExceptionWhenUserNotFound() {

        when(userRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.deleteUser(999L))
                .isInstanceOf(NoSuchElementException.class)
                .hasMessage("Пользователь с ID 999 не найден");

        verify(userRepository).findById(999L);
        verify(userRepository, never()).delete(any(User.class));
    }
}
