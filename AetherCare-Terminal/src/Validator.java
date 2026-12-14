import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Input validation using String methods, Character methods and wrapper classes. */
final class Validator {
    private static final Set<String> BLOOD_GROUPS =
            new HashSet<>(Arrays.asList("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"));

    private Validator() { }

    static void requireText(String value, String label, int max) throws InvalidInputException {
        if (value == null || value.isEmpty()) {
            throw new InvalidInputException(label + " cannot be empty.");
        }
        if (value.length() > max) {
            throw new InvalidInputException(label + " can have at most " + max + " characters.");
        }
    }

    static int parseInt(String text, String label, int min, int max) throws InvalidInputException {
        int number;
        try {
            number = Integer.parseInt(text.trim());          // wrapper class
        } catch (NumberFormatException error) {
            throw new InvalidInputException(label + " must be a whole number.");
        }
        if (number < min || number > max) {
            throw new InvalidInputException(label + " must be between " + min + " and " + max + ".");
        }
        return number;
    }

    static double parseDouble(String text, String label, double min, double max) throws InvalidInputException {
        Double number;
        try {
            number = Double.valueOf(text.trim());            // wrapper class
        } catch (NumberFormatException error) {
            throw new InvalidInputException(label + " must be a number.");
        }
        if (number.isNaN() || number.isInfinite() || number < min || number > max) {
            throw new InvalidInputException(label + " must be between " + min + " and " + max + ".");
        }
        return number;
    }

    static void checkUsername(String value) throws InvalidInputException {
        if (value == null || value.length() < 4 || value.length() > 30) {
            throw new InvalidInputException("Username must have 4 to 30 characters.");
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != '.' && c != '_') {
                throw new InvalidInputException("Username can only use letters, digits, '.' and '_'.");
            }
        }
    }

    static void checkPassword(String value) throws InvalidInputException {
        if (value == null || value.length() < 6 || value.length() > 100) {
            throw new InvalidInputException("Password must have at least 6 characters.");
        }
        boolean hasLetter = false;
        boolean hasDigit = false;
        for (char c : value.toCharArray()) {
            if (Character.isLetter(c)) {
                hasLetter = true;
            } else if (Character.isDigit(c)) {
                hasDigit = true;
            }
        }
        if (!hasLetter || !hasDigit) {
            throw new InvalidInputException("Password must contain at least one letter and one digit.");
        }
    }

    /** Letters, spaces and dots only (so "Dr. Ananya Sharma" is fine). */
    static void checkName(String value, String label) throws InvalidInputException {
        requireText(value, label, 120);
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (!Character.isLetter(c) && c != ' ' && c != '.') {
                throw new InvalidInputException(label + " can only contain letters, spaces and dots.");
            }
        }
    }

    static void checkPhone(String value) throws InvalidInputException {
        if (value == null || value.length() != 10) {
            throw new InvalidInputException("Phone number must have exactly 10 digits.");
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                throw new InvalidInputException("Phone number must have digits only.");
            }
        }
    }

    static void checkEmail(String value) throws InvalidInputException {
        requireText(value, "Email", 254);
        int at = value.indexOf('@');
        int dot = value.lastIndexOf('.');
        if (value.contains(" ") || at < 1 || dot < at + 2 || dot == value.length() - 1) {
            throw new InvalidInputException("Enter a valid email such as name@example.com.");
        }
    }

    /** Returns the blood group in upper case, or throws if it is not valid. */
    static String checkBloodGroup(String value) throws InvalidInputException {
        String group = value.trim().toUpperCase();
        if (!BLOOD_GROUPS.contains(group)) {
            throw new InvalidInputException("Blood group must be one of " + BLOOD_GROUPS + ".");
        }
        return group;
    }

    /**
     * Turns "10:00, 14:30" into a sorted list without duplicates.
     * A TreeSet removes duplicates and keeps the times in order.
     */
    static List<LocalTime> parseTimes(String text, String separatorRegex) throws InvalidInputException {
        Set<LocalTime> unique = new TreeSet<>();
        for (String part : text.split(separatorRegex)) {
            if (!part.trim().isEmpty()) {
                unique.add(DateUtil.parseTime(part));
            }
        }
        if (unique.isEmpty()) {
            throw new InvalidInputException("Enter at least one time such as 10:00.");
        }
        return new ArrayList<>(unique);
    }
}
