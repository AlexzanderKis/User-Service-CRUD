package service;

import org.example.dao.UserDAO;
import org.example.entity.UserEntity;
import org.example.exception.UserNotFoundException;
import org.example.service.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Unit тесты для service логики
// Mockito, DAO полностью замокан
@ExtendWith(MockitoExtension.class)
public class UserServiceImplTest {

    UserEntity validUserAlice;
    List<UserEntity> userEntityList;

    String name;
    String nameEmpty;
    String nameNull;

    String email;
    String emailEmpty;
    String emailWrong;
    String emailNull;

    int age;
    int ageZero;
    int ageLessThanZero;
    Integer ageNull;

    @BeforeEach
    void testUserData() {

        validUserAlice = new UserEntity(name, email, age);

        userEntityList = List.of(
                new UserEntity("AL", "AL@mail.com", 69),
                new UserEntity("Bob", "bob@mail.com", 88));

        name = "Alice";
        nameEmpty = "";
        nameNull = null;

        email = "alice@mail.com";
        emailEmpty = "";
        emailWrong = "alice.mail.com";
        emailNull = null;

        age = 77;
        ageZero = 0;
        ageLessThanZero = -77;
        ageNull = null;
    }

    @Mock
    private UserDAO userDAO; // // фейковый DAO - реально в БД ничего не пишет

    @InjectMocks
    private UserServiceImpl userService; // реальный сервис, но с моком DAO внутри

    // вызов дао возвращает сущность (валидные данные, сервис вернул не null, dao.save получил правильные поля)
    // *ArgumentCaptor - перехват аргументов: позволяет заглянуть, что конкретно сервис передал в DAO
    @Test
    void createValidInput_CallsDAO_ReturnEntityTest() {

        when(userDAO.save(any(UserEntity.class)))
                .thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        UserEntity userEntity = userService.create(name, email, age); // user
        assertNotNull(userEntity);

        ArgumentCaptor<UserEntity> userEntityArgumentCaptor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userDAO).save(userEntityArgumentCaptor.capture());
        UserEntity userEntityPassed = userEntityArgumentCaptor.getValue();

        assertEquals("Alice", userEntityPassed.getName());
        assertEquals("alice@mail.com", userEntityPassed.getEmail());
        assertEquals(77, userEntityPassed.getAge());
    }

    // Email без @ невалидный. Должно быть IllegalArgumentException
    @Test
    void emailWithoutSymbolTest() {

        assertThrows(IllegalArgumentException.class, () -> userService.create(name, emailWrong, age));
        verifyNoInteractions(userDAO); // и DAO не должен вызываться
    }

    // age == null невалидно
    @Test
    void nullAgeNotValidTest() {
        assertThrows(IllegalArgumentException.class, () -> userService.create(name, email, ageNull));
        verifyNoInteractions(userDAO);
    }

    // age < 0 - невалидно. IllegalArgumentException, DAO не вызывается
    @Test
    void ageLessThanZeroTest() {
        assertThrows(IllegalArgumentException.class, () -> userService.create(name, email, ageLessThanZero));
        verifyNoInteractions(userDAO);
    }

    // email == null считается допустимым
    @Test
    void nullEmailIsAllowedTest() {
        when(userDAO.save(any(UserEntity.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        UserEntity result = userService.create(name, emailNull, age);

        assertNull(result.getEmail());
        verify(userDAO).save(any(UserEntity.class));
    }

    // DAO вернул Optional с юзером -> сервис возвращает того же юзера
    // Проверяем, что сервис просто прокидывает данные, ничего не теряет
    @Test
    void getByIdReturnUserTest() {
//        UserEntity userEntity = new UserEntity("Test","email@mail.com",77);
        when(userDAO.findById(1L)).thenReturn(Optional.of(validUserAlice));

        assertEquals(validUserAlice, userService.getById(1L));
    }

    // DAO вернул Optional.empty() -> сервис должен бросить UserNotFoundException (не NullPointerException, не что-то ещё)
    @Test
    void getByIdThrowsUserNotFoundExcTest() {
        when(userDAO.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getById(99L));
    }

    // update() Test
    // userDAO.findById() возвращает существующего юзера,
    // userDAO.update() возвращает обновлённого
    //
    // сервис вернул сущность с новыми значениями;
    // verify() в userDAO.update() был передан тот же объект, что вернул findById() (сервис меняет поля существующей сущности, а не создаёт новую)
    @Test
    void updateExistingUserFieldsAndCallDAOTest() {
        when(userDAO.findById(1L)).thenReturn(Optional.of(validUserAlice));
        when(userDAO.update(any(UserEntity.class)))
                .thenAnswer(invocationOnMock -> invocationOnMock.getArgument(0));

        UserEntity userEntityUpdated = userService.update(1L, "Alice1", "alice1mail@mail.com", 99);

        assertEquals("Alice1", userEntityUpdated.getName());
        assertEquals("alice1mail@mail.com", userEntityUpdated.getEmail());
        assertEquals(99, userEntityUpdated.getAge());
        verify(userDAO).update(validUserAlice);
    }

    // update() failed test
    // юзера нет в БД
    // брошен UserNotFoundException
    // userDAO.update() не вызывался (нельзя обновить то, чего нет)
    @Test
    void updateFailedThrowsUserNotFoundExcTest() {
        when(userDAO.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.update(99L, name, email, age));
        verify(userDAO, never()).update(any());
    }

    // Валидация срабатывает раньше обращения к БД
    // Пустое имя nameEmpty -> IllegalArgumentException, и DAO не тронут (findById не вызывается)
    @Test
    void validationBeforeUpdateAndDBTest() {
        assertThrows(IllegalArgumentException.class, () -> userService.update(99L, nameEmpty, email, age));
        verifyNoInteractions(userDAO);
    }

    // DAO удалил (вернул true) -> сервис не бросает исключение и вызывает deleteById ровно один раз
    @Test
    void deleteTrueTest() {
        when(userDAO.deleteById(1L)).thenReturn(true);
        assertDoesNotThrow(() -> userService.delete(1L));
        verify(userDAO).deleteById(1L);
    }

    // DAO не нашёл юзера (вернул false) -> сервис бросает UserNotFoundException
    // контракт между DAO (boolean) и сервисом (исключение)
    @Test
    void deleteFalseTest() {
        when(userDAO.deleteById(99L)).thenReturn(false);
        assertThrows(UserNotFoundException.class, () -> userService.delete(99L));
    }

    //  userDAO.findAll() вернул список -> userService.getAll() возвращает ровно этот же список
    //  Проверяет, что getAll() не фильтрует/не сортирует/не копирует
    @Test
    void getAllReturnDAOListTest() {
        when(userDAO.findAll()).thenReturn(userEntityList);
        assertEquals(userEntityList,userService.getAll());
    }

    //  пустая БД (userDAO.findAll() вернул пустой список)
    //  userService.getAll() должен вернуть пустой список (не null)
    @Test
    void emptyListReturnTest(){
        when(userDAO.findAll()).thenReturn(List.of());
        assertEquals(List.of(), userService.getAll());
    }

//    @ParameterizedTest
//    @NullAndEmptySource
//    @ValueSource(strings = {"   ", "\t"})
//    void create_blankName_throwsAndDaoNotCalled(String name) {
//        assertThrows(IllegalArgumentException.class,
//                () -> userService.create(name, "a@b.com", 20));
//        verifyNoInteractions(userDAO);
//    }


}
