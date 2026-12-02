package Utility;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

// Shared validation + safe input reading (used by both the console and the GUI)
public class InputHelper {

    private InputHelper() { }

    // ---------- Validators ----------
    public static boolean isValidId(String s) {
        return s != null && s.matches("[A-Za-z0-9_-]{1,20}");
    }

    public static boolean isValidTitle(String s) {
        return s != null && s.trim().length() >= 1 && s.trim().length() <= 100
                && s.matches(".*[A-Za-z0-9].*");
    }

    public static boolean isValidAuthor(String s) {
        return s != null && s.trim().matches("[A-Za-z][A-Za-z .,'\\-]{0,59}");
    }

    public static boolean isValidPassword(String s) {
        return s != null && s.matches("\\S{4,30}");
    }

    // Digits only. Returns -1 when the text is not a valid whole number.
    public static int parseDigits(String s) {
        if (s == null || !s.trim().matches("\\d{1,9}")) return -1;
        return Integer.parseInt(s.trim());
    }

    // Year must be EXACTLY 4 digits (0001 is valid, 1 is not) and between 1 and maxYear.
    // Returns -1 when invalid.
    public static int parseYear(String s, int maxYear) {
        if (s == null || !s.trim().matches("\\d{4}")) return -1;
        int y = Integer.parseInt(s.trim());
        return (y >= 1 && y <= maxYear) ? y : -1;
    }

    // Returns null when the text is not a valid YYYY-MM-DD date.
    public static LocalDate parseDate(String s) {
        if (s == null) return null;
        try {
            return LocalDate.parse(s.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // ---------- Console readers (they keep asking until the input is valid) ----------
    public static int readIntInRange(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            int value = parseDigits(sc.nextLine());
            if (value >= min && value <= max) return value;
            System.out.println("Invalid input. Enter digits only, from " + min + " to " + max + ".");
        }
    }

    public static String readTitle(Scanner sc, String prompt, boolean allowBlank) {
        while (true) {
            System.out.print(prompt);
            String in = sc.nextLine().trim();
            if (in.isEmpty() && allowBlank) return "";
            if (isValidTitle(in)) return in;
            System.out.println("Invalid title. Use 1-100 characters with at least one letter or number.");
        }
    }

    public static String readAuthor(Scanner sc, String prompt, boolean allowBlank) {
        while (true) {
            System.out.print(prompt);
            String in = sc.nextLine().trim();
            if (in.isEmpty() && allowBlank) return "";
            if (isValidAuthor(in)) return in;
            System.out.println("Invalid author. Start with a letter; use only letters, spaces and . , ' -");
        }
    }

    // Reads a 4-digit year (yyyy). If allowBlank, pressing Enter returns 0 (= keep old value).
    public static int readYear(Scanner sc, String prompt, int maxYear, boolean allowBlank) {
        while (true) {
            System.out.print(prompt);
            String in = sc.nextLine().trim();
            if (in.isEmpty() && allowBlank) return 0;
            int y = parseYear(in, maxYear);
            if (y > 0) return y;
            System.out.println("Invalid year. Use exactly 4 digits (yyyy), from 0001 to "
                    + String.format("%04d", maxYear) + ". Example: 0987 or 2005.");
        }
    }

    public static boolean readYesNo(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String in = sc.nextLine().trim().toLowerCase();
            if (in.equals("y") || in.equals("yes")) return true;
            if (in.equals("n") || in.equals("no")) return false;
            System.out.println("Please answer with y or n.");
        }
    }

    // Returns null only when allowBlank is true and the user pressed Enter.
    public static LocalDate readDate(Scanner sc, String prompt, boolean allowBlank) {
        while (true) {
            System.out.print(prompt);
            String in = sc.nextLine().trim();
            if (in.isEmpty() && allowBlank) return null;
            LocalDate d = parseDate(in);
            if (d != null) return d;
            System.out.println("Invalid date. Use the format YYYY-MM-DD (example: 2026-11-25).");
        }
    }
}