package ua.fitness.model;

import ua.common.BaseEntity;
import ua.fitness.util.FitnessUtils;
import java.util.Objects;

public class Trainer extends BaseEntity {
    private final String trainerId;
    private final String name;
    private final String specialty;

    public Trainer(String trainerId,String name,String specialty) {
        super();
        this.trainerId=FitnessUtils.requireNotBlank(trainerId,"Trainer ID");
        this.name=FitnessUtils.requireNotBlank(name,"Name");
        this.specialty=FitnessUtils.validateSpecialty(specialty);
    }

    public String getTrainerId() {return trainerId;}
    public String getName() {return name;}
    public String getSpecialty() {return specialty;}

    @Override
    public boolean equals(Object obj) {
        if(this==obj) return true;
        if(obj==null || getClass()!=obj.getClass()) return false;
        Trainer other=(Trainer)obj;
        return trainerId.equals(other.trainerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(trainerId);
    }

    @Override
    public String toString() {
        return "Trainer{trainerId="+trainerId+", name="+name+", specialty="+specialty+", createdAt="+createdAt+"}";
    }
}