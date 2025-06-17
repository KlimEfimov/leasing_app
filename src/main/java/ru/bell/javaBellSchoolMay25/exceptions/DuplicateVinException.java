package ru.bell.javaBellSchoolMay25.exceptions;

public class DuplicateVinException extends RuntimeException {
    public DuplicateVinException(String vin) {
        super("Car with VIN " + vin + " already exists");
    }
}
