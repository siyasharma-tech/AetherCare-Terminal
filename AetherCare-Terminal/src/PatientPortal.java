import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

class PatientPortal extends Portal {

    private final Patient patient;
    private final DoctorDao doctorDao;
    private final PatientDao patientDao;
    private final AppointmentDao appointmentDao;
    private final BookingService booking;
    private final ReminderScheduler reminders;

    PatientPortal(
            ConsoleInput in,
            Patient patient,
            DoctorDao doctorDao,
            PatientDao patientDao,
            AppointmentDao appointmentDao,
            BookingService booking,
            ReminderScheduler reminders) {

        super(in);

        this.patient = patient;
        this.doctorDao = doctorDao;
        this.patientDao = patientDao;
        this.appointmentDao = appointmentDao;
        this.booking = booking;
        this.reminders = reminders;
    }

    @Override
    void run() {

        boolean running = true;

        while (running) {

            System.out.println(
                    "\n=== Patient menu: "
                    + patient.getFullName()
                    + " ==="
            );

            System.out.println("1. Browse doctors");
            System.out.println("2. Book an appointment");
            System.out.println("3. My appointments");
            System.out.println("4. Cancel an appointment");
            System.out.println("5. Update my phone and email");
            System.out.println("6. Smart appointment reminders");
            System.out.println("0. Sign out");

            String choice =
                    in.ask("Choose");

            try {

                switch (choice) {

                    case "1":

                        browseDoctors();
                        break;

                    case "2":

                        bookAppointment();
                        break;

                    case "3":

                        showMyAppointments();
                        break;

                    case "4":

                        cancelAppointment();
                        break;

                    case "5":

                        updateContact();
                        break;

                    case "6":

                        checkSmartReminders();
                        break;

                    case "0":

                        running = false;
                        break;

                    default:

                        System.out.println(
                                "Choose an option from 0 to 6."
                        );
                }

            } catch (
                    InvalidInputException |
                    SlotUnavailableException error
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

        printSessionSummary();
    }

    /** Smart reminder feature. */
    private void checkSmartReminders()
            throws SQLException {

        reminders.checkReminders(
                patient.getId()
        );

        remember(
                "Checked smart appointment reminders"
        );
    }

    /** Sorting with Comparator, filtering with the Stream API. */
    private void browseDoctors()
            throws SQLException, InvalidInputException {

        List<Doctor> all =
                doctorDao.findAll();

        if (all.isEmpty()) {

            System.out.println(
                    "No doctors are registered yet."
            );

            return;
        }

        System.out.println(
                "Show doctors: "
                + "1) best rated  "
                + "2) lowest fee  "
                + "3) most experienced  "
                + "4) by name  "
                + "5) one specialty"
        );

        int choice =
                in.askNumber(
                        "Choose",
                        1,
                        5
                );

        List<Doctor> chosen = all;

        Comparator<Doctor> order =
                Doctor.BY_RATING;

        if (choice == 2) {

            order = Doctor.BY_FEE;

        } else if (choice == 3) {

            order = Doctor.BY_EXPERIENCE;

        } else if (choice == 4) {

            order = Comparator.naturalOrder();

        } else if (choice == 5) {

            Set<String> specialties =
                    new LinkedHashSet<>();

            for (Doctor doctor : all) {

                specialties.add(
                        doctor.getSpecialty()
                );
            }

            System.out.println(
                    "Specialties: "
                    + specialties
            );

            final String wanted =
                    in.askRequired(
                            "Specialty",
                            100
                    );

            chosen =
                    all.stream()
                            .filter(
                                    doctor ->
                                            doctor.getSpecialty()
                                                    .equalsIgnoreCase(wanted)
                            )
                            .collect(
                                    Collectors.toList()
                            );

            if (chosen.isEmpty()) {

                System.out.println(
                        "No doctor found for "
                        + wanted
                        + "."
                );

                return;
            }
        }

        chosen.sort(order);

        Display.printDoctors(
                chosen,
                0
        );

        remember(
                "Browsed doctors"
        );
    }

    private void bookAppointment()
            throws SQLException,
            InvalidInputException,
            SlotUnavailableException {

        List<Doctor> bookable =
                doctorDao.findAll()
                        .stream()
                        .filter(
                                doctor ->
                                        doctor.isAvailable()
                                        && !doctor.getSlots().isEmpty()
                        )
                        .sorted(
                                Doctor.BY_RATING
                        )
                        .collect(
                                Collectors.toList()
                        );

        if (bookable.isEmpty()) {

            System.out.println(
                    "No doctor is taking appointments right now."
            );

            return;
        }

        Display.printDoctors(
                bookable,
                0
        );

        Doctor doctor =
                bookable.get(
                        in.askNumber(
                                "Doctor number",
                                1,
                                bookable.size()
                        ) - 1
                );

        LocalDate[] days =
                DateUtil.nextDays(7);

        String[][] grid =
                booking.buildGrid(
                        doctor,
                        days
                );

        Display.printGrid(
                doctor,
                days,
                grid
        );

        int day =
                in.askNumber(
                        "Day number",
                        1,
                        days.length
                ) - 1;

        int slot =
                in.askNumber(
                        "Time number",
                        1,
                        doctor.getSlots().size()
                ) - 1;

        if (!"Free".equals(
                grid[day][slot])) {

            throw new SlotUnavailableException(
                    "That time is "
                    + grid[day][slot].toLowerCase()
                    + ". Please choose a Free one."
            );
        }

        String reason =
                in.askRequired(
                        "Reason for visit",
                        300
                );

        long id =
                booking.book(
                        patient,
                        doctor,
                        days[day],
                        doctor.getSlots().get(slot),
                        reason
                );

        System.out.println(
                "Booking confirmed! Appointment #"
                + id
                + " with "
                + doctor.getFullName()
                + " on "
                + DateUtil.describe(days[day])
                + " at "
                + DateUtil.formatTime(
                        doctor.getSlots().get(slot)
                )
                + "."
        );

        remember(
                "Booked appointment #" + id
        );
    }

    private void showMyAppointments()
            throws SQLException {

        List<Appointment> mine =
                appointmentDao.findByPatient(
                        patient.getId()
                );

        if (mine.isEmpty()) {

            System.out.println(
                    "You have no appointments yet."
            );

            return;
        }

        Collections.sort(mine);

        Display.printAppointments(
                mine
        );

        remember(
                "Viewed my appointments"
        );
    }

    private void cancelAppointment()
            throws SQLException,
            InvalidInputException {

        List<Appointment> mine =
                appointmentDao.findByPatient(
                        patient.getId()
                );

        Iterator<Appointment> iterator =
                mine.iterator();

        while (iterator.hasNext()) {

            if (!iterator.next().isConfirmed()) {

                iterator.remove();
            }
        }

        if (mine.isEmpty()) {

            System.out.println(
                    "You have no confirmed appointments to cancel."
            );

            return;
        }

        Display.printAppointments(
                mine
        );

        long id =
                Validator.parseInt(
                        in.ask(
                                "Appointment ID to cancel"
                        ),
                        "Appointment ID",
                        1,
                        Integer.MAX_VALUE
                );

        for (Appointment appointment : mine) {

            if (appointment.getId() == id) {

                if (booking.cancel(
                        appointment,
                        patient
                )) {

                    System.out.println(
                            "Appointment #"
                            + id
                            + " cancelled. "
                            + "The slot is free again."
                    );

                    remember(
                            "Cancelled appointment #" + id
                    );

                } else {

                    System.out.println(
                            "Could not cancel appointment #"
                            + id
                            + "."
                    );
                }

                return;
            }
        }

        System.out.println(
                "Appointment #"
                + id
                + " is not one of your confirmed appointments."
        );
    }

    private void updateContact()
            throws SQLException,
            InvalidInputException {

        String phone =
                in.ask(
                        "New phone (10 digits)"
                );

        Validator.checkPhone(phone);

        String email =
                in.ask(
                        "New email"
                );

        Validator.checkEmail(email);

        patientDao.updateContact(
                patient.getId(),
                phone,
                email
        );

        patient.setContact(
                phone,
                email
        );

        System.out.println(
                "Contact details updated."
        );

        remember(
                "Updated contact details"
        );
    }
}