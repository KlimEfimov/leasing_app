package ru.bell.javaBellSchoolMay25.exceptions;

public class DuplicatePassportException extends RuntimeException {
    public DuplicatePassportException(String passport) {
        super("Client with passport " + passport + " already exists");
    }
}
