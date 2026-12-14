import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.ListIterator;

/** Printing helpers, including generic methods. */
final class Display {
    private Display() { }

    static String doctorLine(Doctor doctor) {
        StringBuilder times = new StringBuilder();
        for (LocalTime time : doctor.getSlots()) {
            if (times.length() > 0) {
                times.append(", ");
            }
            times.append(DateUtil.formatTime(time));
        }
        StringBuilder line = new StringBuilder();
        line.append(doctor.getFullName()).append(" | ").append(doctor.getSpecialty())
                .append(" | ").append(doctor.getExperienceYears()).append(" yrs")
                .append(" | Rs. ").append(String.format("%.0f", doctor.getFee()))
                .append(" | rating ").append(String.format("%.1f", doctor.getRating()))
                .append(doctor.isAvailable() ? " | Available" : " | Not available")
                .append(" | Times: ").append(times.length() == 0 ? "none" : times.toString());
        return line.toString();
    }

    /** Numbers doctors with a ListIterator; offset lets page 2 continue from 4, 5, 6... */
    static void printDoctors(List<Doctor> doctors, int offset) {
        ListIterator<Doctor> iterator = doctors.listIterator();
        while (iterator.hasNext()) {
            int number = offset + iterator.nextIndex() + 1;
            Doctor doctor = iterator.next();
            System.out.println(number + ". " + doctorLine(doctor));
        }
    }

    /** Generic method: works for a list of anything that has a toString(). */
    static <T> void printNumbered(List<T> items) {
        int number = 1;
        for (T item : items) {
            System.out.println(number + ". " + item);
            number++;
        }
    }

    /** Wildcard: accepts List<Patient>, List<Doctor>, List<Admin>... */
    static void printPeople(List<? extends Person> people) {
        for (Person person : people) {
            System.out.println(person);
        }
    }

    static void printAppointments(List<Appointment> appointments) {
        for (Appointment appointment : appointments) {
            System.out.println(appointment);
        }
    }

    /** Booking grid: each row is a day (name and date made by java.time), each column a time. */
    static void printGrid(Doctor doctor, LocalDate[] days, String[][] grid) {
        System.out.println("\nSchedule for " + doctor.getFullName() + " (" + doctor.getSpecialty() + ")");
        StringBuilder header = new StringBuilder("Times: ");
        List<LocalTime> slots = doctor.getSlots();
        for (int slot = 0; slot < slots.size(); slot++) {
            header.append(slot + 1).append(") ").append(DateUtil.formatTime(slots.get(slot))).append("   ");
        }
        System.out.println(header);
        for (int day = 0; day < days.length; day++) {
            StringBuilder row = new StringBuilder(String.format("%d) %-20s", day + 1, DateUtil.describe(days[day])));
            for (int slot = 0; slot < slots.size(); slot++) {
                row.append(String.format(" | %d:%-6s", slot + 1, grid[day][slot]));
            }
            System.out.println(row);
        }
    }
}
