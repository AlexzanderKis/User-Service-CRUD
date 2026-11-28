package org.example.exception;

public class DAOSaveException extends RuntimeException {

  public DAOSaveException(){
    System.out.println("?USER_NOT_SAVED?");
  }

  public DAOSaveException(String message) {
    super(message);
  }

}
