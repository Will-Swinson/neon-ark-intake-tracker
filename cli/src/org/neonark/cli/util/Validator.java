package org.neonark.cli.util;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

public class Validator {

    public static final List<String> IDENTIFIER_TYPES    = Arrays.asList("Badge", "Passport", "Visa");
    public static final List<String> ROLES               = Arrays.asList("Admin", "Field", "Rift", "Trainer", "Astral");
    public static final List<String> EMPLOYMENT_STATUSES = Arrays.asList("Active", "OnLeave", "Terminated");
    public static final List<String> CLEARANCE_LEVELS    = Arrays.asList("Alpha", "Omega", "Eclipse");

    private static final Pattern DATE_PATTERN  = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    public static boolean isValidDate(String date) {
        if (isBlank(date) || !DATE_PATTERN.matcher(date).matches()) return false;
        try {
            String[] parts = date.split("-");
            int month = Integer.parseInt(parts[1]);
            int day   = Integer.parseInt(parts[2]);
            return month >= 1 && month <= 12 && day >= 1 && day <= 31;
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean isValidEmail(String email) {
        return !isBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidIdentifierType(String type) {
        return IDENTIFIER_TYPES.stream().anyMatch(t -> t.equalsIgnoreCase(type));
    }

    public static boolean isValidRole(String role) {
        return ROLES.stream().anyMatch(r -> r.equalsIgnoreCase(role));
    }

    public static boolean isValidEmploymentStatus(String status) {
        return EMPLOYMENT_STATUSES.stream().anyMatch(s -> s.equalsIgnoreCase(status));
    }

    public static boolean isValidClearanceLevel(String level) {
        return CLEARANCE_LEVELS.stream().anyMatch(l -> l.equalsIgnoreCase(level));
    }

    public static String normalizeIdentifierType(String type) {
        return IDENTIFIER_TYPES.stream()
                .filter(t -> t.equalsIgnoreCase(type)).findFirst().orElse(type);
    }

    public static String normalizeRole(String role) {
        return ROLES.stream()
                .filter(r -> r.equalsIgnoreCase(role)).findFirst().orElse(role);
    }

    public static String normalizeEmploymentStatus(String status) {
        return EMPLOYMENT_STATUSES.stream()
                .filter(s -> s.equalsIgnoreCase(status)).findFirst().orElse(status);
    }

    public static String normalizeClearanceLevel(String level) {
        return CLEARANCE_LEVELS.stream()
                .filter(l -> l.equalsIgnoreCase(level)).findFirst().orElse(level);
    }
}
