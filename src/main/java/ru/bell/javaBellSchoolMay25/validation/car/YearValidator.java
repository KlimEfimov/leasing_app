package ru.bell.javaBellSchoolMay25.validation.car;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.util.regex.Pattern;

public class YearValidator implements ConstraintValidator<ValidYear, String> {

    private static final Pattern YEAR_PATTERN = Pattern.compile(Constants.POSITIVE_INT);

    @Override
    public boolean isValid(String year, ConstraintValidatorContext constraintValidatorContext) {
        SimpleYearValidator yearValidator = new SimpleYearValidator();
        return yearValidator.isYearValid(year);
    }
}
