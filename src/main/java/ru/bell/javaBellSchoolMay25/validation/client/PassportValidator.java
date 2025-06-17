package ru.bell.javaBellSchoolMay25.validation.client;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.bell.javaBellSchoolMay25.services.ClientService;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.util.regex.Pattern;

public class PassportValidator implements ConstraintValidator<ValidPassport, String> {
    private static final Pattern PASSPORT_PATTERN = Pattern.compile(Constants.PASSPORT_REGEX);

    @Override
    public boolean isValid(String passport, ConstraintValidatorContext constraintValidatorContext) {
        if (passport == null || passport.isEmpty()) return false;
        String formattedPassport = ClientService.formatPassport(passport);
        return PASSPORT_PATTERN.matcher(formattedPassport).matches();
    }
}