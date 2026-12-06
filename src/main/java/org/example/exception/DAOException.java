package org.example.exception;

public class DAOException extends RuntimeException {

    public DAOException(){
        System.out.println("?DAO_EXCEPTION?");
    }

    public DAOException(String message) {
        System.out.println("DAOException: "+message);
    }

    public DAOException(String s, String s2, String s3){
        System.out.printf("DAOException: "+s+s2+s3);
    }
}
