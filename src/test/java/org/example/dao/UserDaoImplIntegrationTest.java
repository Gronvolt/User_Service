
package org.example.dao;

import org.example.models.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class UserDaoImplIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17-alpine")
                    .withDatabaseName("test_db")
                    .withUsername("test_user")
                    .withPassword("test_password");

    private static SessionFactory sessionFactory;

    private UserDaoImpl userDao;

    @BeforeAll
    static void setUp() {
        sessionFactory = new Configuration()
                .addAnnotatedClass(User.class)
                .setProperty("hibernate.connection.driver_class",
                        "org.postgresql.Driver")
                .setProperty("hibernate.connection.url",
                        postgres.getJdbcUrl())
                .setProperty("hibernate.connection.username",
                        postgres.getUsername())
                .setProperty("hibernate.connection.password",
                        postgres.getPassword())
                .setProperty("hibernate.dialect",
                        "org.hibernate.dialect.PostgreSQLDialect")
                .setProperty("hibernate.hbm2ddl.auto", "create-drop")
                .setProperty("hibernate.show_sql", "false")
                .buildSessionFactory();
    }

    @AfterAll
    static void tearDown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }

    @BeforeEach
    void setUpTest() {
        userDao = new UserDaoImpl(sessionFactory);

        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();

            session.createMutationQuery("DELETE FROM User")
                    .executeUpdate();

            tx.commit();
        }
    }

    private User createUser() {
        return new User(
                "Олег",
                "Грёнвольт",
                LocalDate.of(1995, 5, 15)
        );
    }

    @Test
    @DisplayName("Сохранение пользователя")
    void save_shouldSaveUser() {
        User user = createUser();
        User savedUser = userDao.save(user);

        assertNotNull(savedUser.getId());
        assertEquals("Олег", savedUser.getName());
        assertEquals("Грёнвольт", savedUser.getLastname());
        assertNotNull(savedUser.getCreatedAt());
    }

    @Test
    @DisplayName("Поиск существующего пользователя по ID")
    void findById_shouldReturnUser() {
        User savedUser = userDao.save(createUser());
        Optional<User> result = userDao.findById(savedUser.getId());

        assertTrue(result.isPresent());
        assertEquals(savedUser.getId(), result.get().getId());
        assertEquals("Олег", result.get().getName());
    }

    @Test
    @DisplayName("Поиск несуществующего пользователя по ID")
    void findById_shouldReturnEmpty() {
        Optional<User> result = userDao.findById(-1L);

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Получение всех пользователей")
    void findAll_shouldReturnAllUsers() {
        userDao.save(createUser());

        userDao.save(new User(
                "Иван",
                "Иванов",
                LocalDate.of(1990, 1, 10)
        ));

        List<User> users = userDao.findAll();

        assertEquals(2, users.size());
    }

    @Test
    @DisplayName("Обновление пользователя")
    void update_shouldUpdateUser() {
        User savedUser = userDao.save(createUser());

        savedUser.setName("Александр");
        savedUser.setLastname("Петров");

        User updatedUser = userDao.update(savedUser);

        assertEquals("Александр", updatedUser.getName());
        assertEquals("Петров", updatedUser.getLastname());

        User result = userDao.findById(savedUser.getId())
                .orElseThrow();

        assertEquals("Александр", result.getName());
        assertEquals("Петров", result.getLastname());
    }

    @Test
    @DisplayName("Удаление пользователя")
    void delete_shouldRemoveUser() {
        User savedUser = userDao.save(createUser());

        userDao.delete(savedUser);

        Optional<User> result =
                userDao.findById(savedUser.getId());

        assertTrue(result.isEmpty());
    }
}
