package org.example;

import org.example.dao.UserDAO;
import org.example.dao.UserDAOImpl;
import org.example.service.UserService;
import org.example.service.UserServiceImpl;
import org.example.util.HibernateUtil;

// для запуска через докер -> docker run --name postgres-userDB -e POSTGRES_USER=postgres123 -e POSTGRES_PASSWORD=postgres123 -e POSTGRES_DB=userDB -p 5432:5432 -d postgres
// создать пользователя postgres123 -> docker exec -it postgres-userDB psql -U postgres -d userDB -c "CREATE USER postgres123 WITH PASSWORD 'postgres123' SUPERUSER;"
// удалить бд -> docker rm -f postgres-userDB
// сохранить данные перед удалением -> docker exec postgres-userDB pg_dump -U postgres userDB > userDB_backup.sql
public class Main {

    public static void main(String[] args) { // user-service main app file
        System.out.println("Hello, World!");

        UserDAO userDAO = new UserDAOImpl();
        UserService userService = new UserServiceImpl(userDAO);
        ConsoleUI consoleUI = new ConsoleUI(userService);

        try {
            consoleUI.run();
        } finally {
            HibernateUtil.shotDown();
        }
//        run();
    }
/*
    public static void run(){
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
                        System.out.println("bye");
                        return;
                    }
                    default -> System.out.println("?UNKNOWN_COMMAND?");
                }
            } catch (UserNotFoundException | IllegalArgumentException e) {
                System.out.println("Error: "+e.getMessage());
            } catch (DAOException e){
                System.out.println("DB error: "+e.getMessage());
            } catch (Exception e){
                System.out.println("Unknown error: "+e.getMessage());
            }
        }
    }

    private static void printMenu(){
        System.out.print("""
                       *user-service*
                     select option below
                1 -> create user
                2 -> find user by id
                3 -> list of all users
                4 -> update user
                5 -> delete user
                0 -> exit
                """);
    }

    private static void createUser(){
        System.out.println("Name: ");
        String name = scanner.nextLine();
        System.out.println("Email: ");
        String email = scanner.nextLine();
        System.out.println("Age: ");
        Integer age = readIntOrDefault(null);

        UserEntity createdUser = userService.create(name,email,age);
        System.out.println("User created: "+createdUser);
    }

    private static void findById(){
        System.out.println("Id: ");
        Long id = readLong();
        System.out.println(userService.getById(id));
    }

    private static void findAll(){
        List<UserEntity> userEntityList = userService.getAll();
        if (userEntityList.isEmpty()){
            System.out.println("No users in DB");
        } else {
            userEntityList.forEach(System.out::println);
        }
    }

    private static void updateUser(){
        System.out.println("update id: ");
        Long id = readLong();
        System.out.println("update name: ");
        String name = scanner.nextLine().trim();
        System.out.println("update email: ");
        String email = scanner.nextLine().trim();
        System.out.println("update age: ");
        Integer age = readIntOrDefault(null);

        UserEntity updatedUser = userService.update(id,name,email,age);
        System.out.println("User updated: "+updatedUser);
    }

    private static void deleteUser(){
        System.out.println("Type user id to delete: ");
        Long id = readLong();
        userService.delete(id);
        System.out.println("User deleted: "+id);
    }

    // для проверки правильности id
    private static Long readLong(){
        while (true){
            try {
                return Long.parseLong(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("type number: ");
            }
        }
    }

    // для проверки правильности age
    private static Integer readIntOrDefault(Integer defaultVal){
        String string = scanner.nextLine().trim();
        if (string.isEmpty()){
            return defaultVal;
        }
        try {
            return Integer.parseInt(string);
        } catch (NumberFormatException e) {
            System.out.println("invalid num, default value assumed: ");
            return defaultVal;
        }
    }
 */
}