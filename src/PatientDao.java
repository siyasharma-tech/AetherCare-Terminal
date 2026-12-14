import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

class PatientDao {

    List<Patient> findAll() throws SQLException {
        String sql = "SELECT id, username, full_name, age, phone, email, blood_group FROM patients ORDER BY full_name";
        List<Patient> patients = new ArrayList<>();
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                patients.add(new Patient(rows.getLong("id"), rows.getString("username"),
                        rows.getString("full_name"), rows.getInt("age"), rows.getString("phone"),
                        rows.getString("email"), rows.getString("blood_group")));
            }
        }
        return patients;
    }

    /** UPDATE: the patient changes their phone and email. */
    void updateContact(long patientId, String phone, String email) throws SQLException {
        String sql = "UPDATE patients SET phone = ?, email = ? WHERE id = ?";
        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, phone);
            statement.setString(2, email);
            statement.setLong(3, patientId);
            statement.executeUpdate();
        }
    }
}
