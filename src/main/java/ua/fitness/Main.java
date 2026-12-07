package ua.fitness;

import ua.fitness.model.*;
import ua.fitness.loader.*;
import ua.fitness.exception.InvalidDataException;
import ua.fitness.util.FitnessUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDate;
import java.util.List;

public class Main {
    private static final Logger log=LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        log.info("Application started");

        System.out.println("\nLoading members:");
        List<Member> members=MemberLoader.load("data/members.csv");

        System.out.println("\nLoading trainers:");
        List<Trainer> trainers=TrainerLoader.load("data/trainers.csv");

        System.out.println("\nMissing file:");
        MemberLoader.load("data/missing.csv");

        System.out.println("\nCustom exception:");
        try {
            MemberLoader.parseLine("10010,Anna,wrong-date",1);
        } catch(InvalidDataException e) {
            log.warn("Invalid member data: {}",e.getMessage());
        }

        if(!members.isEmpty() && !trainers.isEmpty()) {
            Member member=members.get(0);
            Trainer trainer=trainers.get(0);

            MembershipPass pass=new MembershipPass(
                    "P01",member,MembershipType.PREMIUM,
                    LocalDate.of(2026,12,1),
                    LocalDate.of(2026,12,31),1500);

            log.info("Created membership pass: {}",pass);

            WorkoutSession session=new WorkoutSession(
                    trainer,pass,LocalDate.of(2026,12,10),60);

            log.info("Created workout session: {}",session);

            System.out.println("\nDomain validation:");
            try {
                new WorkoutSession(trainer,pass,LocalDate.of(2026,12,10),10);
            } catch(IllegalArgumentException e) {
                log.warn("Invalid workout session: {}",e.getMessage());
            }

            System.out.println("\nPass duration: "+FitnessUtils.passDurationDays(pass));
            System.out.println("Price per day: "+FitnessUtils.formatMoney(FitnessUtils.pricePerDay(pass)));
        }

        log.info("Application finished successfully");
    }
}