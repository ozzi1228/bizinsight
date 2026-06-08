package com.ssafy.bizinsight.global.util;
public class StringParser {

    public static Long parseLong(String s) {
        if (isNullOrBlank(s) || isPlaceholder(s)) return 0L;

        try {
            return Long.parseLong(clean(s));
        } catch (Exception e) {
            return 0L;
        }
    }

    public static Integer parseInt(String s) {
        if (isNullOrBlank(s) || isPlaceholder(s)) return 0;

        try {
            return Integer.parseInt(clean(s));
        } catch (Exception e) {
            return 0;
        }
    }

    public static Double parseDouble(String s) {
        if (isNullOrBlank(s) || isPlaceholder(s)) return 0.0;

        try {
            return Double.parseDouble(clean(s));
        } catch (Exception e) {
            return 0.0;
        }
    }

    private static boolean isPlaceholder(String s) {
        s = s.trim();
        return s.equals("-") || s.equals("--");
    }

    private static String clean(String s) {
        return s
            .trim()
            .replace(",", "")
            .replace("%", "");
    }

    private static boolean isNullOrBlank(String s) {
        return s == null || s.isBlank();
    }
}

