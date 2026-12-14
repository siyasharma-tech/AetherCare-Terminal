import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

class Doctor extends Person implements Comparable<Doctor> {
    // Comparators used for sorting (highest rating / most experience first).
    static final Comparator<Doctor> BY_FEE = (a, b) -> Double.compare(a.fee, b.fee);
    static final Comparator<Doctor> BY_RATING = (a, b) -> Double.compare(b.rating, a.rating);
    static final Comparator<Doctor> BY_EXPERIENCE = (a, b) -> Integer.compare(b.experienceYears, a.experienceYears);

    private final String specialty;
    private final int experienceYears;
    private final double fee;
    private final double rating;
    private final boolean available;
    private List<LocalTime> slots = new ArrayList<>();

    Doctor(long id, String username, String fullName, String specialty,
           int experienceYears, double fee, double rating, boolean available) {
        super(id, username, fullName);
        this.specialty = specialty;
        this.experienceYears = experienceYears;
        this.fee = fee;
        this.rating = rating;
        this.available = available;
    }

    @Override
    String getRole() {
        return "Doctor";
    }

    String getSpecialty() { return specialty; }

    int getExperienceYears() { return experienceYears; }

    double getFee() { return fee; }

    double getRating() { return rating; }

    boolean isAvailable() { return available; }

    List<LocalTime> getSlots() { return slots; }

    void setSlots(List<LocalTime> slots) { this.slots = slots; }

    /** Natural order = alphabetical by name. */
    @Override
    public int compareTo(Doctor other) {
        return getFullName().compareToIgnoreCase(other.getFullName());
    }

    @Override
    public String toString() {
        return super.toString() + " | " + specialty;
    }
}
