import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

class Appointment implements Comparable<Appointment> {
    private final long id;
    private final long patientId;
    private final long doctorId;
    private final String patientName;
    private final String doctorName;
    private final LocalDate date;
    private final LocalTime time;
    private final String reason;
    private final String status;

    Appointment(long id, long patientId, long doctorId, String patientName, String doctorName,
                LocalDate date, LocalTime time, String reason, String status) {
        this.id = id;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.patientName = patientName;
        this.doctorName = doctorName;
        this.date = date;
        this.time = time;
        this.reason = reason;
        this.status = status;
    }

    long getId() { return id; }

    long getPatientId() { return patientId; }

    long getDoctorId() { return doctorId; }

    String getPatientName() { return patientName; }

    String getDoctorName() { return doctorName; }

    LocalDate getDate() { return date; }

    LocalTime getTime() { return time; }

    String getReason() { return reason; }

    String getStatus() { return status; }

    boolean isConfirmed() { return "Confirmed".equals(status); }

    LocalDateTime getDateTime() { return LocalDateTime.of(date, time); }

    /** Natural order = earliest date, then earliest time, then id. */
    @Override
    public int compareTo(Appointment other) {
        int byDate = date.compareTo(other.date);
        if (byDate != 0) {
            return byDate;
        }
        int byTime = time.compareTo(other.time);
        if (byTime != 0) {
            return byTime;
        }
        return Long.compare(id, other.id);
    }

    @Override
    public String toString() {
        return String.format("#%d | %s %s | Patient: %s | %s | %s | Reason: %s",
                id, DateUtil.describe(date), DateUtil.formatTime(time),
                patientName, doctorName, status, reason);
    }
}
