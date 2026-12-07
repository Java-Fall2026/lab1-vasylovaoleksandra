package ua.fitness;
import ua.fitness.exception.InvalidDataException;
import ua.fitness.model.*;
import ua.fitness.loader.*;
import ua.fitness.util.FitnessUtils;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

class FitnessTest {
    @Test
    void validMember() throws InvalidDataException {
        Member member=MemberLoader.parseLine("10001,Anna Smith,2003-05-15",2);
        assertEquals("10001",member.taxId());
        assertEquals("Anna Smith",member.fullName());
    }

    @Test
    void validTrainer() throws InvalidDataException {
        Trainer trainer=TrainerLoader.parseLine("T01,Alex Brown,GYM",2);
        assertEquals(Specialty.GYM,trainer.specialty());
    }

    @Test
    void invalidAge() {
        assertThrows(InvalidDataException.class,
                ()->MemberLoader.parseLine("10002,Kate,2020-01-01",3));
    }

    @Test
    void invalidDate() {
        assertThrows(InvalidDataException.class,
                ()->MemberLoader.parseLine("10003,Anna,wrong-date",4));
    }

    @Test
    void invalidSpecialty() {
        assertThrows(InvalidDataException.class,
                ()->TrainerLoader.parseLine("T02,John,BOXING",3));
    }

    @Test
    void invalidFields() {
        assertThrows(InvalidDataException.class,
                ()->TrainerLoader.parseLine("T03,Anna",4));
    }

    private MembershipPass createPass() {
        Member member=new Member("10001","Anna Smith",LocalDate.of(2003,5,15));
        return new MembershipPass("P01",member,MembershipType.PREMIUM,
                LocalDate.of(2026,12,1),LocalDate.of(2026,12,31),1500);
    }

    @Test
    void passDuration() {
        assertEquals(30L,FitnessUtils.passDurationDays(createPass()));
    }

    @Test
    void pricePerDay() {
        assertEquals(50.0,FitnessUtils.pricePerDay(createPass()),0.001);
    }

    @Test
    void invalidDuration() {
        Trainer trainer=new Trainer("T01","Alex Brown",Specialty.GYM);
        assertThrows(IllegalArgumentException.class,
                ()->new WorkoutSession(trainer,createPass(),
                        LocalDate.of(2026,12,10),10));
    }
}