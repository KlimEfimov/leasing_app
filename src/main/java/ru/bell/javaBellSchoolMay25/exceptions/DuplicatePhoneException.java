package ru.bell.javaBellSchoolMay25.exceptions;

public class DuplicatePhoneException extends RuntimeException {
  public DuplicatePhoneException(String phone) {
    super("Client with phone " + phone + " already exists");
  }
}
