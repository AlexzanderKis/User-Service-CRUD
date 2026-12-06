package org.example.exception;

public class DAOException extends RuntimeException {

    public DAOException(){
        System.out.println("?DAO_EXCEPTION?");
    }

    public DAOException(String message) {
        System.out.println("DAOException: "+message);
    }

    public DAOException(String message, Throwable cause) {
        System.out.println("DAOException: "+ message + cause);
    }

    public DAOException(String str, String id, String name, Throwable cause){
        System.out.printf("DAOException: " + str + id + name + cause);
    }
}
