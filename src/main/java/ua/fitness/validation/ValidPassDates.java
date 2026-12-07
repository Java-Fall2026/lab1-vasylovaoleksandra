package ua.fitness.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy=PassDatesValidator.class)
public @interface ValidPassDates {
    String message() default "Дата завершення має бути пізнішою за дату початку";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}