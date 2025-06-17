package ru.bell.javaBellSchoolMay25.validation.client;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ru.bell.javaBellSchoolMay25.services.ClientService;
import ru.bell.javaBellSchoolMay25.util.Constants;

import java.util.regex.Pattern;

public class PhoneValidator implements ConstraintValidator<ValidPhone, String> {
    private static final Pattern PHONE_PATTERN = Pattern.compile(Constants.PHONE_REGEX);

    @Override
    public boolean isValid(String phone, ConstraintValidatorContext constraintValidatorContext) {
        if (phone == null || phone.isEmpty()) return false;
        String formattedPhone = ClientService.formatPhone(phone);
        return PHONE_PATTERN.matcher(formattedPhone).matches();
    }
}
