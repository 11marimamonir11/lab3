package com.example.validation;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ValidX.Validator.class)
public @interface ValidX {
    String message() default "X должен быть числом от -3 до 3";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Validator implements ConstraintValidator<ValidX, Double> {
        @Override
        public boolean isValid(Double x, ConstraintValidatorContext context) {
            return x == null || Double.isFinite(x) && x >= -3 && x <= 3;
        }
    }
}
