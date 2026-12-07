package ua.fitness.model;

import ua.fitness.util.FitnessUtils;
import java.time.LocalDate;

public record WorkoutSession(Trainer trainer,MembershipPass pass,LocalDate sessionDate,int durationMinutes) {
    public WorkoutSession {
        trainer=FitnessUtils.requireNotNull(trainer,"Trainer");
        pass=FitnessUtils.requireNotNull(pass,"Pass");
        sessionDate=FitnessUtils.validateSessionDate(sessionDate,pass);
        durationMinutes=FitnessUtils.validateDuration(durationMinutes);
    }
}