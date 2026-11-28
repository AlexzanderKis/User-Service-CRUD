package org.example.exception;

public class DAONotFoundException extends RuntimeException {

    public DAONotFoundException() {
        System.out.println("?USER_NOT_FOUND?");
    }

    public DAONotFoundException(Long userId) {
        System.out.println("?USER_NOT_FOUND? UserID-> "+userId);
    }

}
