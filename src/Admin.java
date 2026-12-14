class Admin extends Person {
    Admin(long id, String username, String fullName) {
        super(id, username, fullName);
    }

    @Override
    String getRole() {
        return "Admin";
    }
}
