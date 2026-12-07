package ua.fitness.util;

import ua.fitness.model.MembershipPass;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Arrays;

public final class FitnessUtils {
    static final String[] SPECIALTIES={"YOGA","CROSSFIT","PILATES","GYM"};
    static final String[] TYPES={"STANDARD","PREMIUM","VIP","STUDENT"};

    private FitnessUtils() {}

    public static <T> T requireNotNull(T value,String field) {
        return ValidationHelper.requireNotNull(value,field);
    }

    public static String requireNotBlank(String value,String field) {
        return ValidationHelper.requireNotBlank(value,field);
    }

    public static double requirePositive(double value,String field) {
        return ValidationHelper.requirePositive(value,field);
    }

    private static String checkValue(String value,String field,String[] allowed) {
        String normalized=FormatHelper.normalize(requireNotBlank(value,field));
        for(String item:allowed)
            if(item.equals(normalized)) return normalized;
        throw new IllegalArgumentException(field+" must be one of "+Arrays.toString(allowed)+", got: "+value);
    }

    public static String validateSpecialty(String value) {
        return checkValue(value,"Specialty",SPECIALTIES);
    }

    public static String validateType(String value) {
        return checkValue(value,"Type",TYPES);
    }

    public static LocalDate validateBirthDate(LocalDate date) {
        requireNotNull(date,"Birth date");
        if(date.isAfter(LocalDate.now().minusYears(ValidationHelper.MIN_AGE)))
            throw new IllegalArgumentException("Member must be at least 16 years old, got birth date: "+date);
        return date;
    }

    public static LocalDate validateEndDate(LocalDate start,LocalDate end) {
        requireNotNull(start,"Start date");
        requireNotNull(end,"End date");
        if(!end.isAfter(start))
            throw new IllegalArgumentException("End date must be after "+start+", got: "+end);
        return end;
    }

    public static LocalDate validateSessionDate(LocalDate date,MembershipPass pass) {
        requireNotNull(date,"Session date");
        requireNotNull(pass,"Pass");
        if(date.isBefore(pass.getStartDate()) || date.isAfter(pass.getEndDate()))
            throw new IllegalArgumentException("Session date must be between "+pass.getStartDate()+" and "+pass.getEndDate()+", got: "+date);
        return date;
    }

    public static int validateDuration(int value) {
        return ValidationHelper.requireInRange(value,ValidationHelper.MIN_DURATION,ValidationHelper.MAX_DURATION,"Duration");
    }

    public static String capitalize(String value) {
        return FormatHelper.capitalize(requireNotBlank(value,"Text"));
    }

    public static String formatMoney(double value) {
        return FormatHelper.formatMoney(value);
    }

    public static long passDurationDays(MembershipPass pass) {
        requireNotNull(pass,"Pass");
        return ChronoUnit.DAYS.between(pass.getStartDate(),pass.getEndDate());
    }

    public static double pricePerDay(MembershipPass pass) {
        return pass.getPrice()/passDurationDays(pass);
    }
}
