package ru.bell.javaBellSchoolMay25.exceptions;

public class InconsistentDataException extends RuntimeException {
    public InconsistentDataException(String message) {
        super(message);
    }
}