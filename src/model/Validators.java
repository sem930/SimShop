package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

public class Validators {
    private static final String NAME_REGEX = "^[А-Яа-яЁёA-Za-z-]+(\\s+[А-Яа-яЁёA-Za-z-]+)+$";
    private static final String SERIES_REGEX = "^\\d{4}$";
    private static final String NUMBER_REGEX = "^\\d{6}$";
    private static final String CODE_REGEX = "^\\d{3}-\\d{3}$";
    private static final String PHONE_REGEX = "^\\+7\\d{10}$";

    private static final DateTimeFormatter STRICT_DATE_FMT = DateTimeFormatter
            .ofPattern("dd.MM.uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    public static boolean isValidFullName(String s) {
        return s != null && s.trim().matches(NAME_REGEX);
    }

    public static boolean isValidPassportSeries(String s) {
        return s != null && s.trim().matches(SERIES_REGEX);
    }

    public static boolean isValidPassportNumber(String s) {
        return s != null && s.trim().matches(NUMBER_REGEX);
    }

    public static boolean isValidDepartmentCode(String s) {
        return s != null && s.trim().matches(CODE_REGEX);
    }

    public static boolean isValidPhone(String s) {
        return s != null && s.trim().matches(PHONE_REGEX);
    }

    public static boolean isValidDate(String s) {
        if (s == null || s.isBlank()) {
            return false;
        }
        try {
            LocalDate.parse(s.trim(), STRICT_DATE_FMT);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }
}