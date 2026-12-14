# AetherCare – Console Appointment Desk (Java + MySQL)

Console only: no frontend. Java for the program, MySQL (SQL) for the data.
Course: Programming in Java (25CSE0202), Project Milestone – Test 3.

## 1. Set up the database (once)

In MySQL Workbench run, in this order:

1. `database/aethercare.sql`  (drops and re-creates the `aethercare` database)
2. `database/seed.sql`        (demo doctors and one demo admin)

Demo logins: doctors `dr.ananya`, `dr.rahul`, `dr.simran`, `dr.arjun`, `dr.meera`, `dr.vikram`
with password `doctor123`; admin `admin` / `admin123`. Patients sign up themselves.

## 2. Compile and run (from this folder)

macOS / Linux:
```sh
javac -d out src/*.java
JAR="$HOME/.m2/repository/com/mysql/mysql-connector-j/9.4.0/mysql-connector-j-9.4.0.jar"
java -cp "out:$JAR" AetherCareApp
```
Windows: use `;` instead of `:` in `-cp "out;C:\path\to\mysql-connector-j-9.4.0.jar"`.

The program asks for your MySQL user and password. Optional environment variables:
`AETHERCARE_DB_URL`, `AETHERCARE_DB_USER`, `AETHERCARE_DB_PASSWORD`.

## 3. How it works

```
1. Doctor   2. Patient   3. Admin   0. Exit
   -> 1. Sign In (username + password)   2. Sign Up (details for that role)
      -> role menu
```

Sign-up asks for: **Patient** – name, age, phone, email, blood group.
**Doctor** – name, specialty, experience, fee, regular daily times.
**Admin** – name and the admin access code `AETHER-ADMIN` (change it in `AetherCareApp.java`).

**No typing of dates or times when booking.** `java.time` reads the system clock and the
patient sees the next 7 days with the day name and date already written
(e.g. `Wednesday 25-11-2026`), with each time marked Free / Booked / Past.
The patient only picks numbers.

## 4. Where each topic from the notice is used

| Topic in the notice | Where |
|---|---|
| Classes, objects, constructors, this/static | every class; `Database`, `Validator` (static) |
| Inheritance, polymorphism, abstraction, interfaces | `Person` (abstract) → `Patient`, `Doctor`, `Admin`; `Portal` (abstract) → three portals; `Comparable`, `Runnable` |
| Multi-dimensional arrays | `BookingService.buildGrid`, `Display.printGrid` (`String[][]`) |
| String, StringBuilder, StringBuffer, wrappers | `Validator`, `Display`, `NotificationWorker` (StringBuffer), `Integer`/`Double`/`Long` |
| Checked/unchecked exceptions, try/catch/finally, multi-catch, throw/throws, custom exceptions | `InvalidInputException`, `SlotUnavailableException`, `AuthException`; menus in all portals; `finally` in `AetherCareApp` |
| Collections: ArrayList, LinkedList, HashSet, LinkedHashSet, TreeSet, HashMap, TreeMap, Queue/Deque/PriorityQueue | `DoctorDao`, `Validator` (TreeSet, HashSet), `PatientPortal` (LinkedHashSet), `NotificationQueue` (LinkedList as Queue), `Portal` (ArrayDeque), `DoctorPortal` (PriorityQueue), `AppointmentDao.countByStatus` (TreeMap) |
| Iterator / ListIterator | `PatientPortal.cancelAppointment`, `Display.printDoctors` |
| Comparable / Comparator, sorting | `Doctor`, `Appointment`, `Collections.sort` |
| Multithreading: Thread/Runnable, start/run/sleep/join/interrupt, states, priorities, daemon | `ConcurrencyDemo` (admin option 8), `NotificationWorker`, `AetherCareApp.main` |
| Synchronization, race conditions, intrinsic locks | `BookingService.book`, `ConcurrencyDemo` |
| wait / notify / notifyAll, producer-consumer | `NotificationQueue` |
| JDBC: DriverManager, Connection, PreparedStatement, executeQuery/executeUpdate, ResultSet, CRUD | `Database`, `UserDao`, `DoctorDao`, `PatientDao`, `AppointmentDao` |
| Lambda, functional interfaces, method references, Stream API (filter, map, sorted, distinct) | `PatientPortal.browseDoctors` / `bookAppointment`, `AdminPortal.viewAppointments`, `Doctor` comparators |
| Generics, wildcards, diamond | `Display.printNumbered`, `Display.printPeople` |
| Character streams, FileReader/Writer | `LogFiles` (notification worker and admin option 7) |

## 5. Files created while running

`notifications.log` is written by the background thread and can be viewed from admin option 7.
