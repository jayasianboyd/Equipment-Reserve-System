package system.models;

public class Staff {
    private String staffID;
    private String name;
    private String email;
    private String password;
    private String role;

    public Staff(String staffID, String name, String email, String password, String role) {
        this.staffID = staffID;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getStaffID() {
        return staffID;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }
}
