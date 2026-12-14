import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

class ReminderScheduler {

    private final AppointmentDao appointmentDao;
    private final NotificationQueue notifications;

    ReminderScheduler(
            AppointmentDao appointmentDao,
            NotificationQueue notifications) {

        this.appointmentDao = appointmentDao;
        this.notifications = notifications;
    }

    void checkReminders(long patientId) throws SQLException {

        List<Appointment> appointments =
                appointmentDao.findByPatient(patientId);

        LocalDateTime now = LocalDateTime.now();
        boolean found = false;

        for (Appointment appointment : appointments) {

            if (!appointment.isConfirmed()) {
                continue;
            }

            LocalDateTime appointmentTime =
                    appointment.getDateTime();

            if (!appointmentTime.isAfter(now)) {
                continue;
            }

            long minutesRemaining =
                    Duration.between(
                            now,
                            appointmentTime
                    ).toMinutes();

            if (minutesRemaining <= 24 * 60) {
                found = true;

                System.out.println(
                        "\nSMART REMINDER"
                );

                System.out.println(
                        "----------------------------------------"
                );

                System.out.println(
                        "Appointment ID : #"
                        + appointment.getId()
                );

                System.out.println(
                        "Doctor         : "
                        + appointment.getDoctorName()
                );

                System.out.println(
                        "Date           : "
                        + DateUtil.describe(
                                appointment.getDate()
                        )
                );

                System.out.println(
                        "Time           : "
                        + DateUtil.formatTime(
                                appointment.getTime()
                        )
                );

                System.out.println(
                        "Reason         : "
                        + appointment.getReason()
                );

                System.out.println(
                        "Time remaining : "
                        + formatRemaining(
                                minutesRemaining
                        )
                );

                System.out.println(
                        "----------------------------------------"
                );

                String message =
                        "Reminder: Appointment #"
                        + appointment.getId()
                        + " with "
                        + appointment.getDoctorName()
                        + " is scheduled for "
                        + DateUtil.describe(
                                appointment.getDate()
                        )
                        + " at "
                        + DateUtil.formatTime(
                                appointment.getTime()
                        );

                try {

                    notifications.publish(message);

                } catch (InterruptedException error) {

                    Thread.currentThread().interrupt();
                }
            }
        }
        if (!found) {
            System.out.println("No upcoming appointments in the next 24 hours.");
        }
    }

    private String formatRemaining(long minutes) {

        if (minutes < 60) {
            return minutes + " minutes";
        }

        long hours = minutes / 60;
        long remainingMinutes = minutes % 60;

        if (remainingMinutes == 0) {
            return hours + " hours";
        }

        return hours
                + " hours "
                + remainingMinutes
                + " minutes";
    }
}