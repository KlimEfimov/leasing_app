package ru.bell.javaBellSchoolMay25.validation.car;

import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;

import java.util.Arrays;
import java.util.Set;

@Component
public class CarSearchValidator {

    private static final Set<String> ALLOWED_ATTRIBUTES = Set.of(
            "vin", "brand", "model", "year", "status"
    );

    public void validateAttribute(String attribute) {
        if (!ALLOWED_ATTRIBUTES.contains(attribute.toLowerCase())) {
            throw new IllegalArgumentException(
                    "Invalid search attribute. Allowed: " + ALLOWED_ATTRIBUTES);
        }
    }

    public void validateValue(String attribute, String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Search value cannot be empty");
        }

        switch (attribute.toLowerCase()) {
            case "year":
                try {
                    Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("Year must be a number");
                }
                break;
            case "status":
                try {
                    CarStatus.valueOf(value.toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(
                            "Invalid status. Allowed: " + Arrays.toString(CarStatus.values()));
                }
                break;
        }
    }




}
