package ua.fitness.model;

import ua.fitness.util.FitnessUtils;
import java.time.LocalDate;
import java.util.Comparator;

public record Member(String taxId,String fullName,LocalDate birthDate) implements Comparable<Member> {
    public Member {
        taxId=FitnessUtils.requireNotBlank(taxId,"Tax ID");
        fullName=FitnessUtils.requireNotBlank(fullName,"Full name");
        birthDate=FitnessUtils.validateBirthDate(birthDate);
    }

    @Override
    public int compareTo(Member other) {
        return Comparator.comparing(Member::taxId)
                .thenComparing(Member::fullName)
                .thenComparing(Member::birthDate)
                .compare(this,other);
    }
}
