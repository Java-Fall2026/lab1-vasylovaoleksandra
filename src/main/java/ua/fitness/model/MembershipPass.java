package ua.fitness.model;

import ua.fitness.util.FitnessUtils;
import java.time.LocalDate;

public record MembershipPass(String passCode,Member member,MembershipType type,LocalDate startDate,LocalDate endDate,double price) {
    public MembershipPass {
        passCode=FitnessUtils.requireNotBlank(passCode,"Pass code");
        member=FitnessUtils.requireNotNull(member,"Member");
        type=FitnessUtils.requireNotNull(type,"Type");
        startDate=FitnessUtils.requireNotNull(startDate,"Start date");
        endDate=FitnessUtils.validateEndDate(startDate,endDate);
        price=FitnessUtils.requirePositive(price,"Price");
    }
}