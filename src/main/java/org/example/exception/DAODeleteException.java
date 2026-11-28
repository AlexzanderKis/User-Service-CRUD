package org.example.exception;

public class DAODeleteException extends RuntimeException {

    public DAODeleteException(){
        System.out.println("?FAILED_TO_DELETE?");
    }

    public DAODeleteException(Long userId) {
        System.out.println("FAILED TO DELETE USER: "+userId);
    }
}
