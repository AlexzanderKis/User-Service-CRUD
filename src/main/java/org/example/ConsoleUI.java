package org.example;

import org.example.entity.UserEntity;
import org.example.exception.DAOException;
import org.example.exception.UserNotFoundException;
import org.example.service.UserService;

import java.util.List;
import java.util.Scanner;

// консольный интерфейс
public class ConsoleUI {

    private final UserService userService;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleUI(UserService userService) {
        this.userService = userService;
    }

    public void run(){
        while (true){
            printMenu();
            String select = scanner.nextLine().trim();

            try {
                switch (select){
                    case "1" -> createUser();
                    case "2" -> findById();
                    case "3" -> findAll();
                    case "4" -> updateUser();
                    case "5" -> deleteUser();
                    case "0" -> {
                        System.out.println("...");
                        return;
                    }
                    default -> System.out.println("?UNKNOWN_COMMAND?");
                }
            } catch (UserNotFoundException | IllegalArgumentException | NullPointerException e) {
                System.out.println("Ошибка: "+e.getMessage());

            } catch (DAOException e){
                System.out.println("Ошибка в БД: "+e.getMessage());

            } catch (Exception e){
                System.out.println("Неизвестная ошибка: "+e.getMessage());
            }
        }
    }

    private void printMenu(){
        System.out.print("""
                1 -> Создать
                2 -> Найти по id
                3 -> Список всех
                4 -> Изменить юзера по ID
                5 -> Удалить юзера
                0 -> Выход
                """);
    }

    private void createUser(){
        System.out.println("Имя: ");
        String name = scanner.nextLine();
        System.out.println("Email: ");
        String email = scanner.nextLine();
        System.out.println("Возраст: ");
        Integer age = readIntOrDefault(null);

        UserEntity createdUser = userService.create(name,email,age);
        System.out.println("Юзер создан: "+createdUser);
    }

    private void findById(){
        System.out.println("Id: ");
        Long id = readLong();
        System.out.println(userService.getById(id));
    }

    private void findAll(){
        List<UserEntity> userEntityList = userService.getAll();

        if (userEntityList.isEmpty()){
            System.out.println("БД пуст");
        } else {
            userEntityList.forEach(System.out::println);
        }
    }

    private void updateUser(){
        System.out.println("Выбрать ID юзера: ");
        System.out.println(userService.getAll());
        Long id = readLong();
        System.out.println("Новое имя: ");

        String name = scanner.nextLine().trim();
        System.out.println("Новый email: ");

        String email = scanner.nextLine().trim();
        System.out.println("Новый age: ");

        Integer age = readIntOrDefault(null);

        UserEntity updatedUser = userService.update(id,name,email,age);
        System.out.println("Юзер изменён: "+updatedUser);
    }

    private void deleteUser(){
        System.out.println("Введите ID юзера на удаление: ");
        Long id = readLong();
        userService.delete(id);
        System.out.println("Юзер удален: "+id);
    }

    // для проверки правильности id
    private Long readLong(){
        while (true){
            try {
                return Long.parseLong(scanner.nextLine().trim());

            } catch (NumberFormatException e) {
                System.out.println("type number: ");
            }
        }
    }

    // для проверки правильности age
    private Integer readIntOrDefault(Integer defaultVal){
        String string = scanner.nextLine().trim();

        if (string.isEmpty()){
            return defaultVal;
        }

        try {
            return Integer.parseInt(string);
        } catch (NumberFormatException e) {
//            System.out.println("invalid num, default value assumed: ");
            System.out.println("Невалидные данные. Принято дефолтное значение: ");
            return defaultVal;
        }
    }
}
