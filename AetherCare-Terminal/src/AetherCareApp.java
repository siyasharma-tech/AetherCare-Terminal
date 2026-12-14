import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;
// Main entry point of the AetherCare application.

// Initializes database services and starts the application menu

/** Entry point: role menu -> sign in / sign up -> role portal. */
public class AetherCareApp {

    private final ConsoleInput in;
    private final UserDao userDao = new UserDao();
    private final DoctorDao doctorDao = new DoctorDao();
    private final PatientDao patientDao = new PatientDao();
    private final AppointmentDao appointmentDao = new AppointmentDao();
    private final BookingService booking;
    private final ReminderScheduler reminders;

    private AetherCareApp(ConsoleInput in, NotificationQueue notifications) {
        this.in = in;

        this.booking = new BookingService(
                appointmentDao,
                notifications
        );

        this.reminders = new ReminderScheduler(
                appointmentDao,
                notifications
        );
    }

    public static void main(String[] args) {

        ConsoleInput input = new ConsoleInput();

        NotificationQueue notifications =
                new NotificationQueue(50);

        Thread worker =
                new Thread(
                        new NotificationWorker(notifications),
                        "notification-worker"
                );

        try {

            String url =
                    System.getenv("AETHERCARE_DB_URL");

            String user =
                    System.getenv("AETHERCARE_DB_USER");

            String password =
                    System.getenv("AETHERCARE_DB_PASSWORD");

            if (url == null) {
                url = "jdbc:mysql://localhost:3306/aethercare";
            }

            if (user == null) {

                user = input.ask(
                        "MySQL user (Enter for root)"
                );

                if (user.isEmpty()) {
                    user = "root";
                }
            }

            if (password == null) {

                password = input.ask(
                        "MySQL password for " + user
                );
            }

            Database.configure(
                    url,
                    user,
                    password
            );

            try (Connection test = Database.connect()) {

                System.out.println(
                        "Connected to MySQL."
                );
            }

            worker.setDaemon(true);
            worker.setPriority(
                    Thread.NORM_PRIORITY - 1
            );

            worker.start();

            new AetherCareApp(
                    input,
                    notifications
            ).mainMenu();

        } catch (SQLException error) {

            System.out.println(
                    "Could not open MySQL: "
                    + error.getMessage()
            );

        } catch (
                NoSuchElementException |
                IllegalStateException error
        ) {

            System.out.println(
                    "\nInput closed. Goodbye."
            );

        } finally {

            notifications.close();

            try {

                worker.join(3000);

            } catch (InterruptedException error) {

                worker.interrupt();
                Thread.currentThread().interrupt();
            }

            input.close();
        }
    }

    private void mainMenu() {

        boolean running = true;

        while (running) {

            System.out.println(
                    "\n=== AetherCare Appointment Desk ==="
            );

            System.out.println("1. Doctor");
            System.out.println("2. Patient");
            System.out.println("3. Admin");
            System.out.println("0. Exit");

            String choice =
                    in.ask("Choose your role");

            String role;

            switch (choice) {

                case "1":
                    role = "Doctor";
                    break;

                case "2":
                    role = "Patient";
                    break;

                case "3":
                    role = "Admin";
                    break;

                case "0":
                    running = false;
                    continue;

                default:
                    System.out.println(
                            "Choose 1, 2, 3 or 0."
                    );
                    continue;
            }

            Person user = authenticate(role);

            if (user != null) {

                createPortal(user).run();
            }
        }

        System.out.println("Goodbye!");
    }

    private Portal createPortal(Person user) {

        if (user instanceof Doctor) {

            return new DoctorPortal(
                    in,
                    (Doctor) user,
                    doctorDao,
                    appointmentDao
            );

        } else if (user instanceof Patient) {

            return new PatientPortal(
                    in,
                    (Patient) user,
                    doctorDao,
                    patientDao,
                    appointmentDao,
                    booking,
                    reminders
            );
        }

        return new AdminPortal(
                in,
                (Admin) user,
                doctorDao,
                patientDao,
                appointmentDao
        );
    }

    /** Sign in / sign up menu. Returns the signed-in user, or null to go back. */
    private Person authenticate(String role) {

        while (true) {

            System.out.println(
                    "\n--- " + role + " ---"
            );

            System.out.println("1. Sign In");
            System.out.println("2. Sign Up");
            System.out.println("0. Back");

            String choice =
                    in.ask("Choose");

            try {

                switch (choice) {

                    case "1":

                        String username =
                                in.ask("Username");

                        String password =
                                in.ask("Password");

                        Person person =
                                userDao.signIn(
                                        role,
                                        username,
                                        password
                                );

                        System.out.println(
                                "Welcome, "
                                + person.getFullName()
                                + "!"
                        );

                        return person;

                    case "2":

                        signUp(role);
                        break;

                    case "0":

                        return null;

                    default:

                        System.out.println(
                                "Choose 1, 2 or 0."
                        );
                }

            } catch (
                    AuthException |
                    InvalidInputException error
            ) {

                System.out.println(
                        error.getMessage()
                );

            } catch (SQLException error) {

                System.out.println(
                        "Database problem: "
                        + error.getMessage()
                );
            }
        }
    }

    // ---------- sign up: each role is asked for its own details ----------

    private void signUp(String role)
            throws SQLException, InvalidInputException {

        System.out.println(
                "\nCreate a new " + role + " account"
        );

        String username =
                in.ask(
                        "Choose a username (4-30 letters/digits)"
                );

        Validator.checkUsername(username);

        String password =
                in.ask(
                        "Choose a password (6+ characters, letters and digits)"
                );

        Validator.checkPassword(password);

        if (!password.equals(
                in.ask("Type the password again"))) {

            throw new InvalidInputException(
                    "The two passwords do not match."
            );
        }

        String fullName =
                in.ask("Full name");

        Validator.checkName(
                fullName,
                "Full name"
        );

        if (role.equals("Patient")) {

            int age =
                    in.askNumber(
                            "Age",
                            1,
                            120
                    );

            String phone =
                    in.ask("Phone (10 digits)");

            Validator.checkPhone(phone);

            String email =
                    in.ask("Email");

            Validator.checkEmail(email);

            String blood =
                    Validator.checkBloodGroup(
                            in.ask(
                                    "Blood group (A+, A-, B+, B-, AB+, AB-, O+, O-)"
                            )
                    );

            userDao.registerPatient(
                    new Patient(
                            0,
                            username,
                            fullName,
                            age,
                            phone,
                            email,
                            blood
                    ),
                    password
            );

        } else if (role.equals("Doctor")) {

            String specialty =
                    in.ask(
                            "Specialty (e.g. Cardiologist)"
                    );

            Validator.checkName(
                    specialty,
                    "Specialty"
            );

            int experience =
                    in.askNumber(
                            "Years of experience",
                            0,
                            60
                    );

            double fee =
                    Validator.parseDouble(
                            in.ask(
                                    "Consultation fee in Rs."
                            ),
                            "Fee",
                            0,
                            100000
                    );

            List<LocalTime> times =
                    Validator.parseTimes(
                            in.ask(
                                    "Regular daily times, separated by commas (e.g. 10:00,14:30)"
                            ),
                            ","
                    );

            Doctor doctor =
                    new Doctor(
                            0,
                            username,
                            fullName,
                            specialty,
                            experience,
                            fee,
                            0.0,
                            true
                    );

            doctor.setSlots(times);

            userDao.registerDoctor(
                    doctor,
                    password
            );

        } else {

            if (!"AETHER-ADMIN".equals(
                    in.ask("Admin access code"))) {

                throw new InvalidInputException(
                        "Wrong admin access code."
                );
            }

            userDao.registerAdmin(
                    new Admin(
                            0,
                            username,
                            fullName
                    ),
                    password
            );
        }

        System.out.println(
                "Account created. Please sign in now."
        );
    }
}