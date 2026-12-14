import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** CRUD for doctors and their regular times. */
class DoctorDao {
    private static final String DOCTOR_COLUMNS =
            "id, username, full_name, specialty, experience_years, fee, rating, available";

    static Doctor readDoctor(ResultSet rows) throws SQLException {
        return new Doctor(rows.getLong("id"), rows.getString("username"), rows.getString("full_name"),
                rows.getString("specialty"), rows.getInt("experience_years"), rows.getDouble("fee"),
                rows.getDouble("rating"), rows.getBoolean("available"));
    }

    /** READ: every doctor with their regular times, sorted by name. */
    List<Doctor> findAll() throws SQLException {
        String doctorSql = "SELECT " + DOCTOR_COLUMNS + " FROM doctors ORDER BY full_name";
        String slotSql = "SELECT doctor_id, slot_time FROM doctor_slots ORDER BY slot_time";
        List<Doctor> doctors = new ArrayList<>();
        Map<Long, List<LocalTime>> slotsByDoctor = new HashMap<>();
        try (Connection connection = Database.connect()) {
            try (PreparedStatement statement = connection.prepareStatement(doctorSql);
                 ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    doctors.add(readDoctor(rows));
                }
            }
            try (PreparedStatement statement = connection.prepareStatement(slotSql);
                 ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    long doctorId = rows.getLong("doctor_id");
                    slotsByDoctor
                            .computeIfAbsent(doctorId, key -> new ArrayList<>())
                            .add(rows.getTime("slot_time").toLocalTime());
                }
            }
        }
        for (Doctor doctor : doctors) {
            List<LocalTime> times = slotsByDoctor.get(doctor.getId());
            if (times != null) {
                doctor.setSlots(times);
            }
        }
        return doctors;
    }

    /** READ: one doctor by ID along with their regular times. */
    Doctor findById(long id) throws SQLException, InvalidInputException {
        String doctorSql = "SELECT " + DOCTOR_COLUMNS + " FROM doctors WHERE id = ?";
        String slotSql = "SELECT slot_time FROM doctor_slots WHERE doctor_id = ? ORDER BY slot_time";
        try (Connection connection = Database.connect()) {
            Doctor doctor = null;
            try (PreparedStatement statement = connection.prepareStatement(doctorSql)) {
                statement.setLong(1, id);
                try (ResultSet rows = statement.executeQuery()) {
                    if (rows.next()) {
                        doctor = readDoctor(rows);
                    }
                }
            }
            if (doctor == null) {
                throw new InvalidInputException("This doctor account no longer exists.");
            }
            List<LocalTime> slots = new ArrayList<>();
            try (PreparedStatement statement = connection.prepareStatement(slotSql)) {
                statement.setLong(1, id);
                try (ResultSet rows = statement.executeQuery()) {
                    while (rows.next()) {
                        slots.add(rows.getTime("slot_time").toLocalTime());
                    }
                }
            }
            doctor.setSlots(slots);
            return doctor;
        }
    }

    /** CREATE: a new regular time. */
    void addSlot(long doctorId, LocalTime time) throws SQLException, InvalidInputException {
        String sql = "INSERT INTO doctor_slots (doctor_id, slot_time) VALUES (?, ?)";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, doctorId);
            statement.setTime(2, Time.valueOf(time));
            statement.executeUpdate();
        } catch (SQLException error) {
            if (Database.isDuplicateKey(error)) {
                throw new InvalidInputException("You already have " + DateUtil.formatTime(time) + " as a regular time.");
            }
            throw error;
        }
    }

    /** DELETE: remove a regular time. */
    boolean removeSlot(long doctorId, LocalTime time) throws SQLException {
        String sql = "DELETE FROM doctor_slots WHERE doctor_id = ? AND slot_time = ?";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, doctorId);
            statement.setTime(2, Time.valueOf(time));
            return statement.executeUpdate() == 1;
        }
    }

    /** UPDATE: switch availability on or off. */
    void setAvailable(long doctorId, boolean available) throws SQLException {
        String sql = "UPDATE doctors SET available = ? WHERE id = ?";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, available);
            statement.setLong(2, doctorId);
            statement.executeUpdate();
        }
    }

    /** DELETE: admin removes a doctor (only possible if the doctor has no appointment history). */
    boolean delete(long doctorId) throws SQLException, InvalidInputException {
        String sql = "DELETE FROM doctors WHERE id = ?";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, doctorId);
            return statement.executeUpdate() == 1;
        } catch (SQLException error) {
            if (Database.isStillReferenced(error)) {
                throw new InvalidInputException("This doctor has appointment history and cannot be removed. "
                        + "Ask the doctor to switch availability off instead.");
            }
            throw error;
        }
    }
}
