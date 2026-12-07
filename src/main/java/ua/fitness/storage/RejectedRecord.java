package ua.fitness.storage;

import java.util.List;

public record RejectedRecord(int number,List<String> problems) {
    public RejectedRecord {
        problems=List.copyOf(problems);
    }
}