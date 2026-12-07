package ua.fitness.model;

import ua.fitness.util.FitnessUtils;
import java.time.LocalDate;

public record Member(String taxId,String fullName,LocalDate birthDate) {
    public Member {
        taxId=FitnessUtils.requireNotBlank(taxId,"Tax ID");
        fullName=FitnessUtils.requireNotBlank(fullName,"Full name");
        birthDate=FitnessUtils.validateBirthDate(birthDate);
    }
}