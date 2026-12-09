package com.example.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.util.List;

@Target({ElementType.FIELD, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidR.Validator.class)
public @interface ValidR {
    List<Double> ALLOWED = List.of(1.0, 1.5, 2.0, 2.5, 3.0);

    String message() default "R должен быть одним из: 1, 1.5, 2, 2.5, 3";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<ValidR, Double> {
        @Override
        public boolean isValid(Double r, ConstraintValidatorContext context) {
            return r == null || ALLOWED.contains(r);
        }
    }
}
