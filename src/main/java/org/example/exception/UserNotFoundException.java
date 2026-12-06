package org.example.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(){
        System.out.println("?USER_NOT_FOUND?");
    }

    public UserNotFoundException(Long id) {
        System.out.println("?USER_NOT_FOUND? -> userID: "+id);
    }
}
