package ru.bell.javaBellSchoolMay25.validation.client;

import jakarta.persistence.Column;
import org.springframework.stereotype.Component;
import ru.bell.javaBellSchoolMay25.entities.CarStatus;

import java.util.Arrays;
import java.util.Set;

@Component
public class ClientSearchValidator {

    private static final Set<String> ALLOWED_ATTRIBUTES = Set.of(
            "id", "fullname", "passportnumber", "phone"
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
        if (attribute.equalsIgnoreCase("id")) {
            try {
                Integer.parseInt(value);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("ID must be a number");
            }
        }
    }





}


