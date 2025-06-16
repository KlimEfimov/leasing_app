package ru.bell.javaBellSchoolMay25.validation.car;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.bell.javaBellSchoolMay25.services.CarService;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public class PriceValidator implements ConstraintValidator<ValidPrice, String> {

    private static final Pattern PRICE_PATTERN = Pattern.compile(Constants.POSITIVE_BIGDECIMAL);

    @Override
    public boolean isValid(String price, ConstraintValidatorContext constraintValidatorContext) {
        if (price == null || price.isEmpty()) return false;
        String formattedPrice = CarService.formatPrice(price);
        return PRICE_PATTERN.matcher(formattedPrice).matches();
    }
}
