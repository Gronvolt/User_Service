
package org.example.service;

import org.example.dao.UserDao;
import org.example.models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserDao userDao;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User(
                "Олег",
                "Грёнвольт",
                LocalDate.of(1995, 5, 15)
        );

        user.setId(1L);
    }

    @Test
    @DisplayName("Создание пользователя")
    void createUser_shouldReturnSavedUser() {
        when(userDao.save(user)).thenReturn(user);

        User result = userService.createUser(user);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Олег", result.getName());

        verify(userDao).save(user);
    }

    @Test
    @DisplayName("Получение всех пользователей")
    void getAllUsers_shouldReturnUsers() {
        User secondUser = new User(
                "Иван",
                "Иванов",
                LocalDate.of(1990, 1, 10)
        );

        List<User> expectedUsers = List.of(user, secondUser);

        when(userDao.findAll()).thenReturn(expectedUsers);

        List<User> result = userService.getAllUsers();

        assertEquals(2, result.size());
        assertSame(expectedUsers, result);

        verify(userDao).findAll();
    }

    @Test
    @DisplayName("Получение пользователя по ID")
    void getUserInfo_shouldReturnUser() {
        when(userDao.findById(1L))
                .thenReturn(Optional.of(user));

        User result = userService.getUserInfo(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Олег", result.getName());

        verify(userDao).findById(1L);
    }

    @Test
    @DisplayName("Получение несуществующего пользователя")
    void getUserInfo_shouldThrowException() {
        when(userDao.findById(999L))
                .thenReturn(Optional.empty());

        NoSuchElementException exception =
                assertThrows(
                        NoSuchElementException.class,
                        () -> userService.getUserInfo(999L)
                );

        assertEquals(
                "Пользователь с ID 999 не найден",
                exception.getMessage()
        );

        verify(userDao).findById(999L);
        verify(userDao, never()).delete(any());
    }

    @Test
    @DisplayName("Обновление пользователя")
    void updateUser_shouldReturnUpdatedUser() {
        user.setName("Александр");

        when(userDao.update(user)).thenReturn(user);

        User result = userService.updateUser(user);

        assertEquals("Александр", result.getName());

        verify(userDao).update(user);
    }

    @Test
    @DisplayName("Удаление пользователя")
    void deleteUser_shouldDeleteUser() {
        when(userDao.findById(1L))
                .thenReturn(Optional.of(user));

        userService.deleteUser(1L);

        verify(userDao).findById(1L);
        verify(userDao).delete(user);
    }

    @Test
    @DisplayName("Удаление несуществующего пользователя")
    void deleteUser_shouldThrowException() {
        when(userDao.findById(999L))
                .thenReturn(Optional.empty());

        NoSuchElementException exception =
                assertThrows(
                        NoSuchElementException.class,
                        () -> userService.deleteUser(999L)
                );

        assertEquals(
                "Пользователь с ID 999 не найден",
                exception.getMessage()
        );

        verify(userDao).findById(999L);
        verify(userDao, never()).delete(any());
    }
}
