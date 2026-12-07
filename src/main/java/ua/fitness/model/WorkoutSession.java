package ua.fitness.model;

import ua.common.BaseEntity;
import ua.fitness.util.FitnessUtils;
import java.time.LocalDate;
import java.util.Objects;

public class WorkoutSession extends BaseEntity {
    private final Trainer trainer;
    private final MembershipPass pass;
    private final LocalDate sessionDate;
    private final int durationMinutes;

    private WorkoutSession(Trainer trainer,MembershipPass pass,LocalDate sessionDate,int durationMinutes) {
        super();
        this.trainer=FitnessUtils.requireNotNull(trainer,"Trainer");
        this.pass=FitnessUtils.requireNotNull(pass,"Pass");
        this.sessionDate=FitnessUtils.validateSessionDate(sessionDate,pass);
        this.durationMinutes=FitnessUtils.validateDuration(durationMinutes);
    }

    public static WorkoutSession of(Trainer trainer,MembershipPass pass,LocalDate sessionDate,int durationMinutes) {
        return new WorkoutSession(trainer,pass,sessionDate,durationMinutes);
    }

    public Trainer getTrainer() {return trainer;}
    public MembershipPass getPass() {return pass;}
    public LocalDate getSessionDate() {return sessionDate;}
    public int getDurationMinutes() {return durationMinutes;}

    @Override
    public boolean equals(Object obj) {
        if(this==obj) return true;
        if(obj==null || getClass()!=obj.getClass()) return false;
        WorkoutSession other=(WorkoutSession)obj;
        return trainer.equals(other.trainer) && pass.equals(other.pass) && sessionDate.equals(other.sessionDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(trainer,pass,sessionDate);
    }

    @Override
    public String toString() {
        return "WorkoutSession{trainer="+trainer+", pass="+pass+", sessionDate="+sessionDate+", durationMinutes="+durationMinutes+", createdAt="+createdAt+"}";
    }
}