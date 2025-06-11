package ru.bell.javaBellSchoolMay25.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Data
@AllArgsConstructor
@Getter
public class ValidationResult {
    private Map<String, String> errors;

    public ValidationResult() {
        this(new HashMap<>());
    }

    public void addError(String field, String message) {
        this.errors.put(field, message);
    }

    public boolean isValid() {
        return this.errors.isEmpty();
    }
}
