import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalTime;

/** Sign up (INSERT) and sign in (SELECT) for all three roles. */
class UserDao {

    // ---------- sign in ----------

    Patient signInPatient(String username, String password) throws SQLException, AuthException {
        String sql = "SELECT id, username, full_name, age, phone, email, blood_group "
                + "FROM patients WHERE username = ? AND password = ?";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new AuthException("Wrong username or password.");
                }
                return new Patient(rows.getLong("id"), rows.getString("username"),
                        rows.getString("full_name"), rows.getInt("age"), rows.getString("phone"),
                        rows.getString("email"), rows.getString("blood_group"));
            }
        }
    }

    Doctor signInDoctor(String username, String password) throws SQLException, AuthException {
        String sql = "SELECT id, username, full_name, specialty, experience_years, fee, rating, available "
                + "FROM doctors WHERE username = ? AND password = ?";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new AuthException("Wrong username or password.");
                }
                return DoctorDao.readDoctor(rows);
            }
        }
    }

    Admin signInAdmin(String username, String password) throws SQLException, AuthException {
        String sql = "SELECT id, username, full_name FROM admins WHERE username = ? AND password = ?";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new AuthException("Wrong username or password.");
                }
                return new Admin(rows.getLong("id"), rows.getString("username"), rows.getString("full_name"));
            }
        }
    }

    /** One entry point for all roles; the returned object is a Person (polymorphism). */
    Person signIn(String role, String username, String password) throws SQLException, AuthException {
        switch (role) {
            case "Patient":
                return signInPatient(username, password);
            case "Doctor":
                return signInDoctor(username, password);
            default:
                return signInAdmin(username, password);
        }
    }

    // ---------- sign up ----------

    /** True if this role already has a user with that username (used to reject it early at sign up). */
    boolean usernameExists(String role, String username) throws SQLException {
        String table;
        switch (role) {
            case "Patient":
                table = "patients";
                break;
            case "Doctor":
                table = "doctors";
                break;
            default:
                table = "admins";
        }
        String sql = "SELECT 1 FROM " + table + " WHERE username = ?";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    long registerPatient(Patient patient, String password) throws SQLException, InvalidInputException {
        String sql = "INSERT INTO patients (username, password, full_name, age, phone, email, blood_group) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, patient.getUsername());
            statement.setString(2, password);
            statement.setString(3, patient.getFullName());
            statement.setInt(4, patient.getAge());
            statement.setString(5, patient.getPhone());
            statement.setString(6, patient.getEmail());
            statement.setString(7, patient.getBloodGroup());
            statement.executeUpdate();
            return firstKey(statement);
        } catch (SQLException error) {
            if (Database.isDuplicateKey(error)) {
                throw new InvalidInputException("That username is already taken.");
            }
            throw error;
        }
    }

    /** Saves the doctor and the regular times together in one transaction. */
    long registerDoctor(Doctor doctor, String password) throws SQLException, InvalidInputException {
        String doctorSql = "INSERT INTO doctors (username, password, full_name, specialty, experience_years, fee) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String slotSql = "INSERT INTO doctor_slots (doctor_id, slot_time) VALUES (?, ?)";
        try (Connection connection = Database.connect()) {
            connection.setAutoCommit(false);
            try (PreparedStatement statement = connection.prepareStatement(doctorSql, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement slotStatement = connection.prepareStatement(slotSql)) {
                statement.setString(1, doctor.getUsername());
                statement.setString(2, password);
                statement.setString(3, doctor.getFullName());
                statement.setString(4, doctor.getSpecialty());
                statement.setInt(5, doctor.getExperienceYears());
                statement.setInt(6, doctor.getFee());
                statement.executeUpdate();
                long doctorId = firstKey(statement);
                for (LocalTime slot : doctor.getSlots()) {
                    slotStatement.setLong(1, doctorId);
                    slotStatement.setTime(2, Time.valueOf(slot));
                    slotStatement.executeUpdate();
                }
                connection.commit();
                return doctorId;
            } catch (SQLException error) {
                connection.rollback();
                if (Database.isDuplicateKey(error)) {
                    throw new InvalidInputException("That username is already taken.");
                }
                throw error;
            }
        }
    }

    long registerAdmin(Admin admin, String password) throws SQLException, InvalidInputException {
        String sql = "INSERT INTO admins (username, password, full_name) VALUES (?, ?, ?)";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, admin.getUsername());
            statement.setString(2, password);
            statement.setString(3, admin.getFullName());
            statement.executeUpdate();
            return firstKey(statement);
        } catch (SQLException error) {
            if (Database.isDuplicateKey(error)) {
                throw new InvalidInputException("That username is already taken.");
            }
            throw error;
        }
    }

    private static long firstKey(PreparedStatement statement) throws SQLException {
        try (ResultSet keys = statement.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getLong(1);
            }
            throw new SQLException("MySQL returned no generated ID.");
        }
    }
}
