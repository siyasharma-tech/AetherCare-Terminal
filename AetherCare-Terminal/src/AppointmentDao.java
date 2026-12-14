import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

// Stores appointment details in the MySQL database.

// PreparedStatement helps prevent SQL injection attacks.


/** CRUD for appointments. Every query uses PreparedStatement parameters (no string-built SQL values). */
class AppointmentDao {
    private static final String SELECT_BASE =
            "SELECT a.id, a.patient_id, a.doctor_id, p.full_name AS patient_name, d.full_name AS doctor_name, "
            + "a.appointment_date, a.appointment_time, a.reason, a.status "
            + "FROM appointments a JOIN patients p ON p.id = a.patient_id JOIN doctors d ON d.id = a.doctor_id";

    /**
     * CREATE: the INSERT only succeeds when the doctor offers that time and is available.
     * The UNIQUE key in the table stops two patients from holding the same slot.
     */
    long book(long patientId, long doctorId, LocalDate date, LocalTime time, String reason)
            throws SQLException, SlotUnavailableException {
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, reason) "
                + "SELECT ?, d.id, ?, ?, ? FROM doctors d "
                + "JOIN doctor_slots s ON s.doctor_id = d.id "
                + "WHERE d.id = ? AND d.available = TRUE AND s.slot_time = ?";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, patientId);
            statement.setDate(2, Date.valueOf(date));
            statement.setTime(3, Time.valueOf(time));
            statement.setString(4, reason);
            statement.setLong(5, doctorId);
            statement.setTime(6, Time.valueOf(time));
            if (statement.executeUpdate() != 1) {
                throw new SlotUnavailableException("This doctor is not available at that time.");
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new SQLException("MySQL returned no appointment ID.");
            }
        } catch (SQLException error) {
            if (Database.isDuplicateKey(error)) {
                throw new SlotUnavailableException("Someone else has just booked that slot. Please pick another.");
            }
            throw error;
        }
    }

    // ---------- READ ----------

    List<Appointment> findAll() throws SQLException {
        return fetch(null, null);
    }

    List<Appointment> findByPatient(long patientId) throws SQLException {
        return fetch("a.patient_id = ?", patientId);
    }

    List<Appointment> findByDoctor(long doctorId) throws SQLException {
        return fetch("a.doctor_id = ?", doctorId);
    }

    private List<Appointment> fetch(String where, Long parameter) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE);
        if (where != null) {
            sql.append(" WHERE ").append(where);
        }
        sql.append(" ORDER BY a.appointment_date, a.appointment_time, a.id");
        List<Appointment> list = new ArrayList<>();
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {
            if (parameter != null) {
                statement.setLong(1, parameter);
            }
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    list.add(new Appointment(rows.getLong("id"), rows.getLong("patient_id"),
                            rows.getLong("doctor_id"), rows.getString("patient_name"),
                            rows.getString("doctor_name"), rows.getDate("appointment_date").toLocalDate(),
                            rows.getTime("appointment_time").toLocalTime(), rows.getString("reason"),
                            rows.getString("status")));
                }
            }
        }
        return list;
    }

    /** Slots already held by this doctor between two dates, as keys like "2026-11-24 10:00". */
    Set<String> bookedKeys(long doctorId, LocalDate from, LocalDate to) throws SQLException {
        String sql = "SELECT appointment_date, appointment_time FROM appointments "
                + "WHERE doctor_id = ? AND appointment_date BETWEEN ? AND ? AND status <> 'Cancelled'";
        Set<String> keys = new HashSet<>();
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, doctorId);
            statement.setDate(2, Date.valueOf(from));
            statement.setDate(3, Date.valueOf(to));
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    keys.add(rows.getDate("appointment_date").toLocalDate() + " "
                            + rows.getTime("appointment_time").toLocalTime());
                }
            }
        }
        return keys;
    }

    // ---------- UPDATE ----------

    boolean cancel(long appointmentId, long patientId) throws SQLException {
        String sql = "UPDATE appointments SET status = 'Cancelled', cancelled_at = CURRENT_TIMESTAMP "
                + "WHERE id = ? AND patient_id = ? AND status = 'Confirmed'";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, appointmentId);
            statement.setLong(2, patientId);
            return statement.executeUpdate() == 1;
        }
    }

    boolean complete(long appointmentId, long doctorId) throws SQLException {
        String sql = "UPDATE appointments SET status = 'Completed' "
                + "WHERE id = ? AND doctor_id = ? AND status = 'Confirmed'";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, appointmentId);
            statement.setLong(2, doctorId);
            return statement.executeUpdate() == 1;
        }
    }

    // ---------- DELETE ----------

    int deleteCancelled() throws SQLException {
        String sql = "DELETE FROM appointments WHERE status = 'Cancelled'";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            return statement.executeUpdate();
        }
    }

    /** Admin summary: how many appointments have each status (sorted by status name). */
    Map<String, Integer> countByStatus() throws SQLException {
        String sql = "SELECT status, COUNT(*) AS total FROM appointments GROUP BY status";
        Map<String, Integer> counts = new TreeMap<>();
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                counts.put(rows.getString("status"), rows.getInt("total"));
            }
        }
        return counts;
    }
}
