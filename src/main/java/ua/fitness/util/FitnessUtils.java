package ua.fitness.util;

import ua.fitness.model.MembershipPass;
import ua.fitness.model.MembershipType;
import ua.fitness.model.Specialty;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class FitnessUtils {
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
        if(date.isBefore(pass.startDate()) || date.isAfter(pass.endDate()))
            throw new IllegalArgumentException("Session date must be between "+pass.startDate()+" and "+pass.endDate()+", got: "+date);
        return date;
    }

    public static int validateDuration(int value) {
        return ValidationHelper.requireInRange(value,ValidationHelper.MIN_DURATION,ValidationHelper.MAX_DURATION,"Duration");
    }

    public static String formatMoney(double value) {
        return FormatHelper.formatMoney(value);
    }

    public static long passDurationDays(MembershipPass pass) {
        requireNotNull(pass,"Pass");
        return ChronoUnit.DAYS.between(pass.startDate(),pass.endDate());
    }

    public static double pricePerDay(MembershipPass pass) {
        return pass.price()/passDurationDays(pass);
    }

    public static String specialtyDescription(Specialty specialty) {
        requireNotNull(specialty,"Specialty");
        return switch(specialty) {
            case YOGA -> "Yoga training";
            case CROSSFIT -> "Crossfit training";
            case PILATES -> "Pilates training";
            case GYM -> "Strength training";
        };
    }

    public static String membershipAccess(MembershipType type) {
        requireNotNull(type,"Type");
        return switch(type) {
            case STANDARD -> "Gym access";
            case PREMIUM -> "Gym and group training";
            case VIP -> "Full access";
            case STUDENT -> "Student gym access";
        };
    }
}