
package org.example.repository;

import org.example.models.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class UserRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17-alpine")
                    .withDatabaseName("test_db")
                    .withUsername("test_user")
                    .withPassword("test_password");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private UserRepository userRepository;

    // 1. Сохранение пользователя
    @Test
    void save_shouldPersistUser() {
        User user = new User(
                "Oleg",
                "Grenvolt",
                LocalDate.of(1998, 5, 15)
        );

        User savedUser = userRepository.saveAndFlush(user);

        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getName()).isEqualTo("Oleg");
        assertThat(savedUser.getLastname()).isEqualTo("Grenvolt");
        assertThat(savedUser.getCreatedAt()).isNotNull();
    }

    // 2. Получение пользователя по ID
    @Test
    void findById_shouldReturnUser() {
        User user = userRepository.saveAndFlush(
                new User("Oleg", "Grenvolt",
                        LocalDate.of(1998, 5, 15))
        );

        Optional<User> result =
                userRepository.findById(user.getId());

        assertThat(result).isPresent();
        assertThat(result.get().getName()).isEqualTo("Oleg");
    }

    // 3. Получение всех пользователей
    @Test
    void findAll_shouldReturnAllUsers() {
        User first = new User(
                "Oleg", "Grenvolt",
                LocalDate.of(1998, 5, 15)
        );

        User second = new User(
                "Alex", "Smith",
                LocalDate.of(2000, 1, 10)
        );

        userRepository.saveAll(List.of(first, second));
        userRepository.flush();

        List<User> result = userRepository.findAll();

        assertThat(result).hasSize(2);
        assertThat(result)
                .extracting(User::getName)
                .containsExactlyInAnyOrder("Oleg", "Alex");
    }

    // 4. Обновление пользователя
    @Test
    void save_shouldUpdateExistingUser() {
        User user = userRepository.saveAndFlush(
                new User("Oleg", "Grenvolt",
                        LocalDate.of(1998, 5, 15))
        );

        user.setName("Alex");
        user.setLastname("Smith");

        User updatedUser = userRepository.saveAndFlush(user);

        assertThat(updatedUser.getId()).isEqualTo(user.getId());
        assertThat(updatedUser.getName()).isEqualTo("Alex");
        assertThat(updatedUser.getLastname()).isEqualTo("Smith");
    }

    // 5. Удаление пользователя
    @Test
    void delete_shouldRemoveUser() {
        User user = userRepository.saveAndFlush(
                new User("Oleg", "Grenvolt",
                        LocalDate.of(1998, 5, 15))
        );

        Long userId = user.getId();

        userRepository.delete(user);
        userRepository.flush();

        assertThat(userRepository.findById(userId)).isEmpty();
    }

    // 6. Поиск несуществующего пользователя
    @Test
    void findById_shouldReturnEmptyWhenUserNotFound() {
        Optional<User> result = userRepository.findById(-1L);

        assertThat(result).isEmpty();
    }
}
