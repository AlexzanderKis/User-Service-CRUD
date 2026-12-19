package dao;

import org.example.dao.UserDAO;
import org.example.dao.UserDAOImpl;
import org.example.entity.UserEntity;
import org.example.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
public class UserDAOImplTest {

    // Интеграционные тесты с Testcontainers
    // Testcontainers + реальный PostgreSQL
    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("userDB")
                    .withUsername("postgres123")
                    .withPassword("postgres123");

    static UserDAO userDAO;

    @BeforeAll
    static void initHibernate() {
        Map<String, Object> overrides = new HashMap<>();
        overrides.put("hibernate.connection.url", postgres.getJdbcUrl());
        overrides.put("hibernate.connection.username", postgres.getUsername());
        overrides.put("hibernate.connection.password", postgres.getPassword());
        overrides.put("hibernate.connection.driver_class", "org.postgresql.Driver");
        overrides.put("hibernate.hbm2ddl.auto", "create-drop"); // чистая схема на старте
        overrides.put("hibernate.show_sql", "false");           // не шумим в тестах

        HibernateUtil.rebuild(overrides);
        userDAO = new UserDAOImpl();
    }

    @AfterAll
    static void shutdown() {
        HibernateUtil.shotDown();
    }

    @BeforeEach
    void cleanDb() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.createNativeMutationQuery(
                    "TRUNCATE TABLE users RESTART IDENTITY CASCADE").executeUpdate();
            tx.commit();
        }
    }

    private static UserEntity user(String name, String email, int age) {
        return new UserEntity(name, email, age);
    }

    // Позитив save()
    // после сохранения у сущности появился id (значит, БД сгенерировала PK);
    // имя сохранилось как было;
    // createdAt заполнился автоматически (@CreationTimestamp)
    // Если id не установился - значит Hibernate не сделал INSERT или
    // неправильно настроен @GeneratedValue
    @Test
    void save_persistsEntityAndSetsId() {
        UserEntity saved = userDAO.save(user("Alice", "alice@x.com", 30));

        assertNotNull(saved.getId());
        assertEquals("Alice", saved.getName());
        assertNotNull(saved.getCreatedAt());
    }

    // Негатив save() пытаемся сохранить двух юзеров с одинаковым email
    // В сущности email помечен как unique=true -> в БД должен быть уникальный индекс.
    // Второй INSERT должен упасть с исключением
    // Проверяем, что DAO не проглатывает ошибку БД
    @Test
    void save_duplicateEmail_throws() {
        userDAO.save(user("A", "dup@x.com", 1));

        assertThrows(Exception.class,
                () -> userDAO.save(user("B", "dup@x.com", 2)));
    }

    // Позитив findById():
    // сохраняем юзера,
    // читаем его по id,
    // проверяем, что вернулся Optional с сущностью и ВСЕ поля совпадают
    // Фактически проверяет правильность маппинга @Column → колонок таблицы
    // Если бы имя колонки было перепутано, поле прочиталось бы null'ом
    @Test
    void findById_existing_returnsUser() {
        UserEntity saved = userDAO.save(user("Bob", "bob@x.com", 25));

        Optional<UserEntity> found = userDAO.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Bob", found.get().getName());
        assertEquals("bob@x.com", found.get().getEmail());
        assertEquals(25, found.get().getAge());
    }

    // Негатив findById(): ищем несуществующий id
    // DAO должен вернуть Optional.empty(), а не исключение -> контракт между DAO и сервисом (сервис потом сам решит, что делать)
    @Test
    void findById_missing_returnsEmpty() {
        assertTrue(userDAO.findById(9999L).isEmpty());
    }

    // Граничный случай findAll(): в БД никого нет -> возвращается пустой список (а не null и не падение)
    // Заодно проверяет, что @BeforeEach действительно очистил таблицу
    @Test
    void findAll_empty_returnsEmptyList() {
        assertTrue(userDAO.findAll().isEmpty());
    }

    // Позитив findAll():
    // сохраняем двух юзеров,
    // читаем всех,
    // проверяем, что вернулись оба и в правильном порядке (ORDER BY id)
    // в native query стоит "ORDER BY u.id".
    @Test
    void findAll_returnsAllOrderedById() {
        UserEntity a = userDAO.save(user("A", "a@x.com", 1));
        UserEntity b = userDAO.save(user("B", "b@x.com", 2));

        List<UserEntity> all = userDAO.findAll();

        assertEquals(2, all.size());
        assertEquals(a.getId(), all.get(0).getId());   // первый — с меньшим id
        assertEquals(b.getId(), all.get(1).getId());   // второй — с большим id
    }

    // Позитив update():
    // сохраняем юзера,
    // меняем поля в объекте,
    // вызываем DAO.update(),
    // заново читаем из БД и проверяем, что изменения реально записались

    // Второй findById() важен: он читает данные из БД, а не из кэша первого уровня (первая сессия уже закрыта)
    // проверяем настоящий UPDATE в БД, а не просто изменение полей в памяти
    @Test
    void update_existing_changesPersistedState() {
        UserEntity saved = userDAO.save(user("Old", "old@x.com", 20));

        saved.setName("New");
        saved.setEmail("new@x.com");
        saved.setAge(25);
        UserEntity updated = userDAO.update(saved);

        assertEquals("New", updated.getName());

        UserEntity fromDb = userDAO.findById(saved.getId()).orElseThrow();
        assertEquals("New", fromDb.getName());
        assertEquals("new@x.com", fromDb.getEmail());
        assertEquals(25, fromDb.getAge());
    }

    //Позитив deleteById():
    // сохраняем юзера, удаляем, ожидаем true (значит, строка была найдена и удалена),
    // повторный findById возвращает empty -> записи в БД нет
    // Проверка findById после delete -> доказывает, что DELETE выполнился, а не просто вернул true
    @Test
    void deleteById_existing_returnsTrueAndRemoves() {
        UserEntity saved = userDAO.save(user("Del", "del@x.com", 40));

        assertTrue(userDAO.deleteById(saved.getId()));
        assertTrue(userDAO.findById(saved.getId()).isEmpty());
    }

    // Негатив deleteById(): удаляем несуществующего
    // Контракт DAO: вернуть false, не бросать исключение (Исключение UserNotFoundException бросает сервис — см. UserServiceImplTest.)
    @Test
    void deleteById_missing_returnsFalse() {
        assertFalse(userDAO.deleteById(12345L));
    }

    // Мета-тест: проверяет, что @BeforeEach действительно чистит таблицу
    // Если предыдущий тест не убрал данные и TRUNCATE не сработал -> здесь findAll() вернёт непустой список и тест упадёт
    @Test
    void beforeEach_cleansTable_isolated() {
        assertTrue(userDAO.findAll().isEmpty());
    }
}