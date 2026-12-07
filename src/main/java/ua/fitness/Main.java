package ua.fitness;

import ua.fitness.model.*;
import ua.fitness.util.FitnessUtils;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        Member member=new Member("10001","Anna Smith",LocalDate.of(2003,5,15));
        Trainer trainer=new Trainer("T01","Alex Brown"," gym ");
        MembershipPass pass=MembershipPass.of("P01",member," premium ",LocalDate.of(2026,12,1),LocalDate.of(2026,12,31),1500);
        WorkoutSession session=WorkoutSession.of(trainer,pass,LocalDate.of(2026,12,10),60);

        System.out.println("Fitness club objects:");
        System.out.println(member);
        System.out.println(trainer);
        System.out.println(pass);
        System.out.println(session);

        System.out.println("\nNormalization:");
        System.out.println(trainer.getSpecialty());
        System.out.println(pass.getType());

        System.out.println("\nException handling:");
        try {
            new Member("10002","Kate",LocalDate.now().minusYears(10));
        } catch(IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        try {
            new Trainer("T02","John","BOX");
        } catch(IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        try {
            WorkoutSession.of(trainer,pass,LocalDate.of(2026,12,10),10);
        } catch(IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("\nObject comparison:");
        Member member2=new Member("10001","Anna Smith",LocalDate.of(2003,5,15));
        Member member3=new Member("10003","Kate Green",LocalDate.of(2000,3,10));

        System.out.println("==: "+(member==member2));
        System.out.println("equals: "+member.equals(member2));
        System.out.println("hashCode: "+(member.hashCode()==member2.hashCode()));
        System.out.println("Different objects: "+member.equals(member3));

        System.out.println("\nCalculations:");
        System.out.println("Pass duration: "+FitnessUtils.passDurationDays(pass)+" days");
        System.out.println("Price per day: "+FitnessUtils.formatMoney(FitnessUtils.pricePerDay(pass))+" UAH");

        System.out.println("\nCreation date: "+member.getCreatedAt());

        // member.createdAt is protected and cannot be accessed here.
        // ValidationHelper is package-private and unavailable here.
        // Model fields are immutable, so setters are not required.
    }
}