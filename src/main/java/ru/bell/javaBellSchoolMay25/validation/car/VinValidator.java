package ru.bell.javaBellSchoolMay25.validation.car;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.util.regex.Pattern;

public class VinValidator implements ConstraintValidator<ValidVin, String> {
    private static final Pattern VIN_PATTERN = Pattern.compile(Constants.VIN_REGEX);

    @Override
    public boolean isValid(String vin, ConstraintValidatorContext context) {
        return vin != null && VIN_PATTERN.matcher(vin).matches();
    }
}
