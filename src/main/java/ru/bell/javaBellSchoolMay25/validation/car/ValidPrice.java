package ru.bell.javaBellSchoolMay25.validation.car;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = PriceValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPrice {
    String message() default "Invalid car price";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
