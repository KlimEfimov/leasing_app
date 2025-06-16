package ru.bell.javaBellSchoolMay25.validation.car;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = VinValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidVin {
    String message() default "Invalid VIN format";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
