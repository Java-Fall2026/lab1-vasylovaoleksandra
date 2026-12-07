package ua.fitness.api;

import java.util.List;

public class ApiException extends RuntimeException {
    private final int status;
    private final List<String> violations;

    public ApiException(int status,String message) {
        this(status,message,List.of());
    }

    public ApiException(int status,String message,List<String> violations) {
        super(message);
        this.status=status;
        this.violations=List.copyOf(violations);
    }

    public int status() {
        return status;
    }

    public List<String> violations() {
        return violations;
    }
}