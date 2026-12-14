import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * All date and time work happens here with the java.time library, so the
 * user never has to type a date: day name and date are produced automatically.
 */
final class DateUtil {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter STAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private DateUtil() { }

    /** "TUESDAY" becomes "Tuesday". */
    static String dayName(LocalDate date) {
        String name = date.getDayOfWeek().toString();
        return name.charAt(0) + name.substring(1).toLowerCase();
    }

    /** Example: "Tuesday 24-11-2026". */
    static String describe(LocalDate date) {
        return dayName(date) + " " + date.format(DATE_FORMAT);
    }

    /**
 * Formats a time value using the 24-hour HH:mm pattern.
 */

    static String formatTime(LocalTime time) {
        return time.format(TIME_FORMAT);
    }

    static String timestamp() {
        return LocalDateTime.now().format(STAMP_FORMAT);
    }

    /** Today and the following days, generated automatically from the system clock. */
    static LocalDate[] nextDays(int count) {
        LocalDate[] days = new LocalDate[count];
        LocalDate today = LocalDate.now();
        for (int i = 0; i < count; i++) {
            days[i] = today.plusDays(i);
        }
        return days;
    }

    static boolean isFuture(LocalDate date, LocalTime time) {
        return LocalDateTime.of(date, time).isAfter(LocalDateTime.now());
    }

    static LocalTime parseTime(String text) throws InvalidInputException {
        try {
            return LocalTime.parse(text.trim(), TIME_FORMAT);
        } catch (DateTimeParseException error) {
            throw new InvalidInputException("Time must look like 09:30 (24-hour HH:mm), not '" + text.trim() + "'.");
        }
    }
}
