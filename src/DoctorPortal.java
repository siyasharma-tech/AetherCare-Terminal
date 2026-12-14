import java.sql.SQLException;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

class DoctorPortal extends Portal {
    private final Doctor account;
    private final DoctorDao doctorDao;
    private final AppointmentDao appointmentDao;

    DoctorPortal(ConsoleInput in, Doctor account, DoctorDao doctorDao, AppointmentDao appointmentDao) {
        super(in);
        this.account = account;
        this.doctorDao = doctorDao;
        this.appointmentDao = appointmentDao;
    }

    @Override
    void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Doctor menu: " + account.getFullName() + " ===");
            System.out.println("1. My profile and regular times");
            System.out.println("2. Confirmed appointments (earliest first)");
            System.out.println("3. All my appointments (newest first)");
            System.out.println("4. Mark an appointment completed");
            System.out.println("5. Add a regular time");
            System.out.println("6. Remove a regular time");
            System.out.println("7. Switch availability on/off");
            System.out.println("0. Sign out");
            String choice = in.ask("Choose");
            try {
                switch (choice) {
                    case "1":
                        System.out.println(Display.doctorLine(doctorDao.findById(account.getId())));
                        break;
                    case "2":
                        showConfirmed();
                        break;
                    case "3":
                        showHistory();
                        break;
                    case "4":
                        completeAppointment();
                        break;
                    case "5":
                        addTime();
                        break;
                    case "6":
                        removeTime();
                        break;
                    case "7":
                        toggleAvailability();
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Choose an option from 0 to 7.");
                }
            } catch (InvalidInputException error) {
                System.out.println(error.getMessage());
            } catch (SQLException error) {
                System.out.println("Database problem: " + error.getMessage());
            }
        }
        printSessionSummary();
    }

    /** A PriorityQueue hands out the earliest appointment first (Appointment is Comparable). */
    private void showConfirmed() throws SQLException {
        PriorityQueue<Appointment> upcoming = new PriorityQueue<>();
        for (Appointment appointment : appointmentDao.findByDoctor(account.getId())) {
            if (appointment.isConfirmed()) {
                upcoming.add(appointment);
            }
        }
        if (upcoming.isEmpty()) {
            System.out.println("No confirmed appointments.");
            return;
        }
        System.out.println(upcoming.size() + " confirmed appointment(s):");
        while (!upcoming.isEmpty()) {
            System.out.println(upcoming.poll());
        }
        remember("Viewed confirmed appointments");
    }

    private void showHistory() throws SQLException {
        List<Appointment> all = appointmentDao.findByDoctor(account.getId());
        if (all.isEmpty()) {
            System.out.println("No appointments yet.");
            return;
        }
        Collections.sort(all, Collections.reverseOrder());
        Display.printAppointments(all);
    }

    private void completeAppointment() throws SQLException, InvalidInputException {
        showConfirmed();
        long id = Validator.parseInt(in.ask("Appointment ID to mark completed (0 = back)"), "Appointment ID", 0, Integer.MAX_VALUE);
        if (id == 0) {
            return;
        }
        if (appointmentDao.complete(id, account.getId())) {
            System.out.println("Appointment #" + id + " marked completed.");
            remember("Completed appointment #" + id);
        } else {
            System.out.println("No confirmed appointment #" + id + " found for you.");
        }
    }

    private void addTime() throws SQLException, InvalidInputException {
        LocalTime time = DateUtil.parseTime(in.ask("New regular time (HH:mm, e.g. 14:30)"));
        doctorDao.addSlot(account.getId(), time);
        System.out.println(DateUtil.formatTime(time) + " added. Patients can book it from tomorrow's list onwards.");
        remember("Added time " + DateUtil.formatTime(time));
    }

    private void removeTime() throws SQLException, InvalidInputException {
        List<LocalTime> times = doctorDao.findById(account.getId()).getSlots();
        if (times.isEmpty()) {
            System.out.println("You have no regular times.");
            return;
        }
        Display.printNumbered(times);
        LocalTime time = times.get(in.askNumber("Time number to remove", 1, times.size()) - 1);
        if (doctorDao.removeSlot(account.getId(), time)) {
            System.out.println(DateUtil.formatTime(time) + " removed.");
            remember("Removed time " + DateUtil.formatTime(time));
        }
    }

    private void toggleAvailability() throws SQLException, InvalidInputException {
        boolean now = doctorDao.findById(account.getId()).isAvailable();
        doctorDao.setAvailable(account.getId(), !now);
        System.out.println("You are now " + (now ? "NOT available" : "available") + " for new bookings.");
        remember("Availability set to " + !now);
    }
}
