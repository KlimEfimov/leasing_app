package ru.bell.javaBellSchoolMay25.validation.car;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.util.regex.Pattern;

public class YearValidator implements ConstraintValidator<ValidYear, String> {

    private static final Pattern YEAR_PATTERN = Pattern.compile(Constants.POSITIVE_INT);

    @Override
    public boolean isValid(String year, ConstraintValidatorContext constraintValidatorContext) {
        if (year == null || year.isEmpty() || !year.matches(Constants.POSITIVE_INT)) return false;
        int yearInt = Integer.parseInt(year);
//        System.out.println("Year: " + yearInt);
//        System.out.println(yearInt >= Constants.MIN_MANUFACTURING_YEAR && yearInt <= Constants.MAX_MANUFACTURING_YEAR);
        return yearInt >= Constants.MIN_MANUFACTURING_YEAR && yearInt <= Constants.MAX_MANUFACTURING_YEAR;
    }
}
