package org.example.exception;

public class DAOUpdateException extends RuntimeException {

  public DAOUpdateException(){
    System.out.println("?UPDATE_FAILED?");
  }

  public DAOUpdateException(String message) {
    super(message);
  }
}
