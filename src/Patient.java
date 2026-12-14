class Patient extends Person {
    private final int age;
    private String phone;
    private String email;
    private final String bloodGroup;

    Patient(long id, String username, String fullName, int age,
            String phone, String email, String bloodGroup) {
        super(id, username, fullName);
        this.age = age;
        this.phone = phone;
        this.email = email;
        this.bloodGroup = bloodGroup;
    }

    @Override
    String getRole() {
        return "Patient";
    }

    int getAge() { return age; }

    String getPhone() { return phone; }

    String getEmail() { return email; }

    String getBloodGroup() { return bloodGroup; }

    void setContact(String phone, String email) {
        this.phone = phone;
        this.email = email;
    }

    @Override
    public String toString() {
        return super.toString() + " | age " + age + " | " + phone + " | " + email + " | " + bloodGroup;
    }
}
