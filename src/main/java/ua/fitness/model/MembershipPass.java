package ua.fitness.model;

import ua.common.BaseEntity;
import ua.fitness.util.FitnessUtils;
import java.time.LocalDate;
import java.util.Objects;

public class MembershipPass extends BaseEntity {
    private final String passCode;
    private final Member member;
    private final String type;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final double price;

    private MembershipPass(String passCode,Member member,String type,LocalDate startDate,LocalDate endDate,double price) {
        super();
        this.passCode=FitnessUtils.requireNotBlank(passCode,"Pass code");
        this.member=FitnessUtils.requireNotNull(member,"Member");
        this.type=FitnessUtils.validateType(type);
        this.startDate=FitnessUtils.requireNotNull(startDate,"Start date");
        this.endDate=FitnessUtils.validateEndDate(startDate,endDate);
        this.price=FitnessUtils.requirePositive(price,"Price");
    }

    public static MembershipPass of(String passCode,Member member,String type,LocalDate startDate,LocalDate endDate,double price) {
        return new MembershipPass(passCode,member,type,startDate,endDate,price);
    }

    public String getPassCode() {return passCode;}
    public Member getMember() {return member;}
    public String getType() {return type;}
    public LocalDate getStartDate() {return startDate;}
    public LocalDate getEndDate() {return endDate;}
    public double getPrice() {return price;}

    @Override
    public boolean equals(Object obj) {
        if(this==obj) return true;
        if(obj==null || getClass()!=obj.getClass()) return false;
        MembershipPass other=(MembershipPass)obj;
        return passCode.equals(other.passCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(passCode);
    }

    @Override
    public String toString() {
        return "MembershipPass{passCode="+passCode+", member="+member+", type="+type+", startDate="+startDate+", endDate="+endDate+", price="+FitnessUtils.formatMoney(price)+", createdAt="+createdAt+"}";
    }
}