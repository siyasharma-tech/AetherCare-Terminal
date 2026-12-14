import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;

/** Booking rules. book() is synchronized so two threads can never pass the same checks together. */
class BookingService {
    private final AppointmentDao appointments;
    private final NotificationQueue notifications;

    BookingService(AppointmentDao appointments, NotificationQueue notifications) {
        this.appointments = appointments;
        this.notifications = notifications;
    }

    /** Rows = the next days, columns = the doctor's regular times. Cells: Free / Booked / Past. */
    String[][] buildGrid(Doctor doctor, LocalDate[] days) throws SQLException {
        List<LocalTime> slots = doctor.getSlots();
        Set<String> taken = appointments.bookedKeys(doctor.getId(), days[0], days[days.length - 1]);
        String[][] grid = new String[days.length][slots.size()];
        for (int day = 0; day < days.length; day++) {
            for (int slot = 0; slot < slots.size(); slot++) {
                LocalTime time = slots.get(slot);
                if (!DateUtil.isFuture(days[day], time)) {
                    grid[day][slot] = "Past";
                } else if (taken.contains(days[day] + " " + time)) {
                    grid[day][slot] = "Booked";
                } else {
                    grid[day][slot] = "Free";
                }
            }
        }
        return grid;
    }

    synchronized long book(Patient patient, Doctor doctor, LocalDate date, LocalTime time, String reason)
            throws SQLException, SlotUnavailableException, InvalidInputException {
        if (!DateUtil.isFuture(date, time)) {
            throw new InvalidInputException("That time has already passed.");
        }
        long id = appointments.book(patient.getId(), doctor.getId(), date, time, reason);
        sendNotification("Appointment #" + id + " CONFIRMED: " + patient.getFullName() + " with " + doctor.getFullName()
                + " on " + DateUtil.describe(date) + " at " + DateUtil.formatTime(time));
        return id;
    }

    // Handles appointment cancellation for the requesting patient.
    
    boolean cancel(Appointment appointment, Patient patient) throws SQLException {
        boolean done = appointments.cancel(appointment.getId(), patient.getId());
        if (done) {
            sendNotification("Appointment #" + appointment.getId() + " CANCELLED by " + patient.getFullName());
        }
        return done;
    }

    private void sendNotification(String message) {
        try {
            notifications.publish(message);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
        }
    }
}
