package ua.fitness.api;

import jakarta.servlet.http.HttpServletRequest;
import ua.fitness.repository.SortOrder;
import java.time.LocalDate;
import java.util.*;

public final class QuerySupport {
    private QuerySupport() {}

    public static void check(HttpServletRequest req,String... allowed) {
        Set<String> names=Set.of(allowed);
        req.getParameterMap().forEach((key,values)->{
            if(!names.contains(key) || values.length!=1)
                throw new ApiException(400,"Некоректний параметр: "+key);
        });
    }

    public static String text(HttpServletRequest req,String key,String fallback) {
        String value=req.getParameter(key);
        if(value==null) return fallback;
        if(value.isBlank())
            throw new ApiException(400,"Порожній параметр: "+key);
        return value.trim();
    }

    public static int integer(HttpServletRequest req,String key,int fallback) {
        int value=Integer.parseInt(text(req,key,String.valueOf(fallback)));
        if(value<0) throw new ApiException(400,"Некоректний параметр: "+key);
        return value;
    }

    public static double number(HttpServletRequest req,String key,double fallback) {
        double value=Double.parseDouble(text(req,key,String.valueOf(fallback)));
        if(!Double.isFinite(value) || value<0)
            throw new ApiException(400,"Некоректний параметр: "+key);
        return value;
    }

    public static LocalDate date(HttpServletRequest req,String key,LocalDate fallback) {
        String value=text(req,key,null);
        if(value==null) return fallback;

        try {
            return LocalDate.parse(value);
        } catch(java.time.format.DateTimeParseException e) {
            throw new ApiException(400,"Некоректна дата: "+key);
        }
    }

    public static SortOrder order(HttpServletRequest req) {
        return SortOrder.valueOf(text(req,"order","ASC").toUpperCase(Locale.ROOT));
    }

    public static <T> List<T> page(HttpServletRequest req,List<T> items) {
        int limit=integer(req,"limit",Integer.MAX_VALUE);
        int offset=integer(req,"offset",0);

        return items.stream().skip(offset).limit(limit).toList();
    }
}