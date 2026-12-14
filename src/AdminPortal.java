import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

class AdminPortal extends Portal {
    private final Admin admin;
    private final DoctorDao doctorDao;
    private final PatientDao patientDao;
    private final AppointmentDao appointmentDao;

    AdminPortal(ConsoleInput in, Admin admin, DoctorDao doctorDao,
                PatientDao patientDao, AppointmentDao appointmentDao) {
        super(in);
        this.admin = admin;
        this.doctorDao = doctorDao;
        this.patientDao = patientDao;
        this.appointmentDao = appointmentDao;
    }

    @Override
    void run() {
        boolean running = true;
        while (running) {
            System.out.println("\n=== Admin menu: " + admin.getFullName() + " ===");
            System.out.println(" 1. View all doctors");
            System.out.println(" 2. View all patients");
            System.out.println(" 3. View appointments (sort / filter)");
            System.out.println(" 4. Booking summary");
            System.out.println(" 5. Delete cancelled appointments");
            System.out.println(" 6. Remove a doctor");
            System.out.println(" 7. View the notification log");
            System.out.println(" 8. Run the multithreading demo");
            System.out.println(" 0. Sign out");
            String choice = in.ask("Choose");
            try {
                switch (choice) {
                    case "1":
                        Display.printDoctors(doctorDao.findAll(), 0);
                        break;
                    case "2":
                        Display.printPeople(patientDao.findAll());
                        break;
                    case "3":
                        viewAppointments();
                        break;
                    case "4":
                        showSummary();
                        break;
                    case "5":
                        System.out.println(appointmentDao.deleteCancelled() + " cancelled appointment(s) deleted.");
                        remember("Deleted cancelled appointments");
                        break;
                    case "6":
                        removeDoctor();
                        break;
                    case "7":
                        viewLog();
                        break;
                    case "8":
                        ConcurrencyDemo.run();
                        remember("Ran the multithreading demo");
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Choose an option from 0 to 8.");
                }
            } catch (InvalidInputException error) {
                System.out.println(error.getMessage());
            } catch (SQLException error) {
                System.out.println("Database problem: " + error.getMessage());
            } catch (IOException error) {
                System.out.println("File problem: " + error.getMessage());
            } catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                running = false;
            }
        }
        printSessionSummary();
    }

    private void viewAppointments() throws SQLException, InvalidInputException {
        List<Appointment> all = appointmentDao.findAll();
        if (all.isEmpty()) {
            System.out.println("No appointments yet.");
            return;
        }
        System.out.println("1) oldest first  2) newest first  3) only Confirmed");
        int choice = in.askNumber("Choose", 1, 3);
        if (choice == 1) {
            Collections.sort(all);
        } else if (choice == 2) {
            Collections.sort(all, Collections.reverseOrder());
        } else {
            all = all.stream().filter(Appointment::isConfirmed).sorted().collect(Collectors.toList());
        }
        Display.printAppointments(all);
        System.out.println(all.size() + " appointment(s) shown.");
    }

    private void showSummary() throws SQLException {
        Map<String, Integer> counts = appointmentDao.countByStatus();
        System.out.println("Appointments by status:");
        int total = 0;
        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            System.out.println("  " + entry.getKey() + ": " + entry.getValue());
            total += entry.getValue();
        }
        System.out.println("  Total: " + total);
        System.out.println("Doctors: " + doctorDao.findAll().size() + " | Patients: " + patientDao.findAll().size());
        System.out.println("Database connections opened in this run: " + Database.getConnectionsOpened());
    }

    private void removeDoctor() throws SQLException, InvalidInputException {
        List<Doctor> doctors = doctorDao.findAll();
        if (doctors.isEmpty()) {
            System.out.println("No doctors to remove.");
            return;
        }
        Display.printDoctors(doctors, 0);
        Doctor doctor = doctors.get(in.askNumber("Doctor number to remove", 1, doctors.size()) - 1);
        String sure = in.ask("Type yes to remove " + doctor.getFullName());
        if (sure.equalsIgnoreCase("yes") && doctorDao.delete(doctor.getId())) {
            System.out.println(doctor.getFullName() + " removed.");
            remember("Removed " + doctor.getFullName());
        } else {
            System.out.println("Nothing removed.");
        }
    }

    private void viewLog() throws IOException {
        try {
            String text = LogFiles.readText();
            System.out.println(text.isEmpty() ? "The log is empty." : text);
        } catch (FileNotFoundException error) {
            System.out.println("No notifications yet. Book or cancel an appointment first.");
        }
    }
}
