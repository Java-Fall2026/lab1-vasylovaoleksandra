package ua.fitness.api;

import java.util.List;

public record ApiError(int status,String message,List<String> violations) {}