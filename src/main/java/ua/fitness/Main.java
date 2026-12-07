package ua.fitness;

import ua.fitness.model.*;
import ua.fitness.util.FitnessUtils;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        Member member=new Member("10001","Anna Smith",LocalDate.of(2003,5,15));
        Trainer trainer=new Trainer("T01","Alex Brown",Specialty.GYM);

        MembershipPass pass=new MembershipPass(
                "P01",member,MembershipType.PREMIUM,
                LocalDate.of(2026,12,1),
                LocalDate.of(2026,12,31),1500);

        WorkoutSession session=new WorkoutSession(
                trainer,pass,LocalDate.of(2026,12,10),60);

        System.out.println("Record objects:");
        System.out.println(member);
        System.out.println(trainer);
        System.out.println(pass);
        System.out.println(session);

        System.out.println("\nRecord components:");
        System.out.println("Name: "+member.fullName());
        System.out.println("Specialty: "+trainer.specialty());
        System.out.println("Pass type: "+pass.type());

        System.out.println("\nEnum values:");
        for(MembershipType type:MembershipType.values()) {
            System.out.println(type+": "+type.getPriceFactor());
        }

        for(Specialty specialty:Specialty.values()) {
            System.out.println(specialty);
        }

        System.out.println("\nInvalid enum value:");
        try {
            MembershipType.valueOf("UNKNOWN");
        } catch(IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\nSwitch expressions:");
        System.out.println(FitnessUtils.specialtyDescription(trainer.specialty()));
        System.out.println(FitnessUtils.membershipAccess(pass.type()));

        System.out.println("\nInvalid record:");
        try {
            new Member("10002","Kate",LocalDate.now().minusYears(10));
        } catch(IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        try {
            new WorkoutSession(trainer,pass,LocalDate.of(2026,12,10),10);
        } catch(IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\nRecord comparison:");
        Member member2=new Member("10001","Anna Smith",LocalDate.of(2003,5,15));

        System.out.println("==: "+(member==member2));
        System.out.println("equals: "+member.equals(member2));
        System.out.println("hashCode: "+(member.hashCode()==member2.hashCode()));

        System.out.println("\nCalculations:");
        System.out.println("Pass duration: "+FitnessUtils.passDurationDays(pass)+" days");
        System.out.println("Price per day: "+FitnessUtils.formatMoney(FitnessUtils.pricePerDay(pass))+" UAH");
    }
}