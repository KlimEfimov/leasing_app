package ru.bell.javaBellSchoolMay25.validation.car;

import jakarta.validation.ConstraintValidatorContext;
import ru.bell.javaBellSchoolMay25.util.Constants;

public class SimpleYearValidator {

    public boolean isYearValid(String year) {
        if (year == null || year.isEmpty() || !year.matches(Constants.POSITIVE_INT)) return false;
        int yearInt = Integer.parseInt(year);
        return yearInt >= Constants.MIN_MANUFACTURING_YEAR && yearInt <= Constants.MAX_MANUFACTURING_YEAR;
    }


}
