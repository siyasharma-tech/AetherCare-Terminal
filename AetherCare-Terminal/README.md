# AetherCare – Hospital Appointment Management System

AetherCare is a **Java console-based hospital appointment management system** backed by a **MySQL** database. It provides separate portals for patients, doctors, and administrators to manage doctor information, appointment slots, bookings, and appointment records.

The project also demonstrates core Java and object-oriented programming concepts, including collections, exception handling, JDBC, file handling, and multithreading.

## Features

### Patient Portal
- Create a patient account and sign in.
- Browse available doctors and filter doctors by specialty.
- Sort doctors by rating, consultation fee, experience, or name.
- View doctor details and available appointment slots.
- Book an appointment by selecting a doctor, date, time, and reason.
- View personal appointment records.
- Cancel appointments.
- Update phone number and email address.

### Doctor Portal
- View doctor profile and regular appointment timings.
- View confirmed appointments in earliest-first order.
- View appointment history.
- Mark appointments as completed.
- Add or remove regular appointment timings.
- Turn doctor availability on or off.

### Admin Portal
- View registered doctors and patients.
- View, sort, and filter appointments.
- View booking summaries.
- Delete cancelled appointment records.
- Remove a doctor.
- View the notification log.
- Run a multithreading demonstration.

### Additional Functionality
- MySQL persistence through JDBC.
- Input validation for fields such as usernames, passwords, phone numbers, email addresses, dates, and appointment times.
- Prepared statements for database queries.
- Database-level uniqueness protection to prevent two active bookings for the same doctor, date, and time.
- A background notification worker that writes booking/cancellation messages to `notifications.log`.
- A producer-consumer queue implemented with synchronized methods, `wait()`, and `notifyAll()`.

## Technology Stack

- **Language:** Java
- **Database:** MySQL
- **Database connectivity:** JDBC
- **Java APIs and concepts:** OOP, inheritance, polymorphism, abstraction, interfaces, collections, comparators, streams, exception handling, file handling, and multithreading.

## Project Structure

```text
AetherCare-Terminal/
├── database/
│   ├── aethercare.sql       # Creates the database and tables
│   └── seed.sql             # Inserts demo admin, doctors, and time slots
├── src/
│   ├── AetherCareApp.java   # Application entry point and role selection
│   ├── PatientPortal.java   # Patient operations
│   ├── DoctorPortal.java    # Doctor operations
│   ├── AdminPortal.java     # Admin operations
│   ├── BookingService.java  # Appointment booking workflow
│   ├── Database.java        # JDBC connection configuration
│   ├── *Dao.java            # Database access classes
│   ├── NotificationQueue.java
│   ├── NotificationWorker.java
│   ├── ConcurrencyDemo.java
│   └── ...                  # Models, validation, utilities, and exceptions
└── README.md
```

## Requirements

Install the following before running the application:

1. **JDK 8 or later** (a newer compatible JDK is also suitable).
2. **MySQL Server 8.0 or later**.
3. **MySQL Connector/J** (the JDBC driver).
4. A terminal or Java IDE such as IntelliJ IDEA, Eclipse, or VS Code.

Make sure the MySQL server is running before starting the application.

## Database Setup

1. Open MySQL Workbench or a MySQL command-line client.
2. Run `database/aethercare.sql` to create the database and tables.
3. Run `database/seed.sql` to insert the sample records.

For example, from the project root:

```bash
mysql -u root -p < database/aethercare.sql
mysql -u root -p < database/seed.sql
```

> **Important:** `aethercare.sql` contains `DROP DATABASE IF EXISTS aethercare`. Running it again will delete and recreate the existing `aethercare` database, including its data. Back up any data you want to keep before running it.

## Demo Login Credentials

The seed script creates the following sample accounts:

| Role | Username | Password |
|---|---|---|
| Admin | `admin` | `admin123` |
| Doctor | `dr.ananya` | `doctor123` |
| Doctor | `dr.rahul` | `doctor123` |
| Doctor | `dr.simran` | `doctor123` |
| Doctor | `dr.arjun` | `doctor123` |
| Doctor | `dr.meera` | `doctor123` |
| Doctor | `dr.vikram` | `doctor123` |

Patients can create their own accounts through the Patient sign-up menu.

## Configure the MySQL Connection

The application reads its database settings from environment variables:

| Variable | Default / behaviour |
|---|---|
| `AETHERCARE_DB_URL` | Defaults to `jdbc:mysql://localhost:3306/aethercare` |
| `AETHERCARE_DB_USER` | If not set, the application asks for the MySQL username (Enter uses `root`) |
| `AETHERCARE_DB_PASSWORD` | If not set, the application asks for the MySQL password |

You can set these variables before launching the program.

**Windows PowerShell:**

```powershell
$env:AETHERCARE_DB_URL = "jdbc:mysql://localhost:3306/aethercare"
$env:AETHERCARE_DB_USER = "root"
$env:AETHERCARE_DB_PASSWORD = "your_mysql_password"
```

**macOS / Linux:**

```bash
export AETHERCARE_DB_URL="jdbc:mysql://localhost:3306/aethercare"
export AETHERCARE_DB_USER="root"
export AETHERCARE_DB_PASSWORD="your_mysql_password"
```

Alternatively, leave the variables unset and enter the requested connection details when the application starts.

## Compile and Run

The project uses the MySQL Connector/J library. Download the Connector/J JAR and note its file path.

Run the following commands from the `AetherCare-Terminal` project root.

### Windows (PowerShell)

Replace the JAR path below with the location of your MySQL Connector/J file:

```powershell
mkdir out -ErrorAction SilentlyContinue
javac -cp ".;lib\mysql-connector-j-<version>.jar" -d out src\*.java
java -cp "out;lib\mysql-connector-j-<version>.jar" AetherCareApp
```

### macOS / Linux

```bash
mkdir -p out
javac -cp ".:lib/mysql-connector-j-<version>.jar" -d out src/*.java
java -cp "out:lib/mysql-connector-j-<version>.jar" AetherCareApp
```

If the Connector/J JAR is stored somewhere else, replace the example path with its actual location. The same JAR must be included in the classpath during both compilation and execution.

After launch, choose a role from the main menu:

- `1` – Doctor
- `2` – Patient
- `3` – Admin
- `0` – Exit

Then sign in with an existing account or choose the sign-up option.

## Multithreading Demonstration

The Admin Portal includes a multithreading demo covering:

- Creating threads using `Runnable` and `Thread`.
- Thread priorities and thread states.
- `start()`, `run()`, `sleep()`, `join()`, and `interrupt()`.
- Daemon threads.
- Synchronization to protect shared appointment-slot data.
- A producer-consumer notification queue using `wait()` and `notifyAll()`.

The notification worker runs in the background and appends notification entries to `notifications.log` in the application's working directory.

## Notes and Limitations

- This is an academic/demo console application, not a production hospital information system.
- The supplied seed accounts use simple demonstration passwords. The current database scripts store passwords as plain text; do not use real patient information or real passwords with this project.
- Keep your MySQL credentials private. Avoid committing them to a public repository.
- The application requires a running MySQL server and the MySQL Connector/J driver; it is not a standalone application.

## Author / Contribution

Add your name, university, course, or contributor details here if required for your submission.

For changes, create a branch, make your updates, and test the application with a separate development database before submitting them.