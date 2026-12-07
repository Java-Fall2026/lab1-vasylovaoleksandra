package ua.fitness.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import ua.fitness.model.MembershipPass;

public class PassDatesValidator implements ConstraintValidator<ValidPassDates,MembershipPass> {
    @Override
    public boolean isValid(MembershipPass pass,ConstraintValidatorContext context) {
        if(pass==null || pass.startDate()==null || pass.endDate()==null)
            return true;
        if(pass.endDate().isAfter(pass.startDate()))
            return true;
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                .addPropertyNode("endDate").addConstraintViolation();
        return false;
    }
}