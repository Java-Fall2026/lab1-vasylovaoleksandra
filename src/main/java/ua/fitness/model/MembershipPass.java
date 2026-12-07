package ua.fitness.model;

import ua.fitness.util.FitnessUtils;
import java.time.LocalDate;
import java.util.Comparator;

public record MembershipPass(String passCode,Member member,MembershipType type,LocalDate startDate,LocalDate endDate,double price) implements Comparable<MembershipPass> {
    public MembershipPass {
        passCode=FitnessUtils.requireNotBlank(passCode,"Pass code");
        member=FitnessUtils.requireNotNull(member,"Member");
        type=FitnessUtils.requireNotNull(type,"Type");
        startDate=FitnessUtils.requireNotNull(startDate,"Start date");
        endDate=FitnessUtils.validateEndDate(startDate,endDate);
        price=FitnessUtils.requirePositive(price,"Price");
    }

    @Override
    public int compareTo(MembershipPass other) {
        int result=Double.compare(price,other.price);
        if(result!=0) return result;
        return Comparator.comparing(MembershipPass::passCode)
                .thenComparing(MembershipPass::member)
                .thenComparing(MembershipPass::type)
                .thenComparing(MembershipPass::startDate)
                .thenComparing(MembershipPass::endDate)
                .compare(this,other);
    }
}
