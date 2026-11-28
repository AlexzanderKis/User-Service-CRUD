package org.example.exception;

public class DAOLoadException extends RuntimeException {

    public DAOLoadException(){
        System.out.println("?USER_NOT_LOAD?");
    }

    public DAOLoadException(String message) {
        super(message);
    }
}
