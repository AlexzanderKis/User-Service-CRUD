package org.example.exception;

public class DAOException extends RuntimeException {

    public DAOException(){
        super("?DAO_EXCEPTION?");
    }

    public DAOException(String message) {
        super("DAOException: "+message);
    }

    public DAOException(String message, Throwable cause) {
        super("DAOException: "+ message + cause);
    }

    public DAOException(String str, String id, String name, Throwable cause){
        super("DAOException: " + str + id + name + cause);
    }
}
