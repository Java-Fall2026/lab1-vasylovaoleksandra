package ua.fitness.model;

import ua.fitness.util.FitnessUtils;

public record Trainer(String trainerId,String name,Specialty specialty) {
    public Trainer {
        trainerId=FitnessUtils.requireNotBlank(trainerId,"Trainer ID");
        name=FitnessUtils.requireNotBlank(name,"Name");
        specialty=FitnessUtils.requireNotNull(specialty,"Specialty");
    }
}