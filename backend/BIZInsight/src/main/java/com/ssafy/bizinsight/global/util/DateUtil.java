package com.ssafy.bizinsight.global.util;


import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * String을 LocalDateTime과 LocalDate로 변환하는 객체
 */
public class DateUtil {

    private static final DateTimeFormatter YYYYMMDD = DateTimeFormatter.ofPattern("yyyyMMdd");

    public static LocalDateTime toLocalDateTime(String yyyymmdd) {
        return LocalDate.parse(yyyymmdd, YYYYMMDD).atStartOfDay();
    }

    public static LocalDate toLocalDate(String yyyymmdd) {
        return LocalDate.parse(yyyymmdd, YYYYMMDD);
    }

    public static String toStringDate(LocalDate yyyymmdd) {
        return yyyymmdd.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
    }

    public static String toStringDateTime(LocalDateTime yyyymmdd) {
        return yyyymmdd.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }

    public static boolean isBusinessDay(LocalDate date) {
        if(!isWeekend(date)) return true;
        else return false;
    }

    public static boolean isWeekend(LocalDate date) {
        DayOfWeek w = date.getDayOfWeek();
        return w == DayOfWeek.SATURDAY || w == DayOfWeek.SUNDAY;
    }
}