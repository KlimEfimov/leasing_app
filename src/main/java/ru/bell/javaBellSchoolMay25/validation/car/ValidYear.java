package ru.bell.javaBellSchoolMay25.validation.car;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = YearValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidYear {
    String message() default "Invalid car manufacture year";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}