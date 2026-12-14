/** Abstract base class for every kind of user. */
abstract class Person {
    private final long id;
    private final String username;
    private String fullName;

    Person(long id, String username, String fullName) {
        this.id = id;
        this.username = username;
        this.fullName = fullName;
    }

    /** Each subclass says which role it is (polymorphism). */
    abstract String getRole();

    long getId() { return id; }

    String getUsername() { return username; }

    String getFullName() { return fullName; }

    @Override
    public String toString() {
        return getRole() + " #" + id + " | " + fullName + " (" + username + ")";
    }
}
