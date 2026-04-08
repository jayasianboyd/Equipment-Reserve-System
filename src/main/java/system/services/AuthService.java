package system.services;

import system.models.Borrower;
import system.models.Staff;
import java.util.Optional;
import java.util.UUID;

public class AuthService {
    private static Borrower currentBorrower;
    private static Staff currentStaff;

    public static boolean login(String username, String password) {
        // Check Staff first
        Optional<Staff> staff = DatabaseService.getInstance().findStaff(username);
        if (staff.isPresent() && staff.get().getPassword().equals(password)) {
            currentStaff = staff.get();
            currentBorrower = null;
            return true;
        }

        // Check Borrower
        Optional<Borrower> borrower = DatabaseService.getInstance().findBorrower(username);
        if (borrower.isPresent() && borrower.get().getPassword().equals(password)) {
            currentBorrower = borrower.get();
            currentStaff = null;
            return true;
        }

        return false;
    }

    public static void logout() {
        currentBorrower = null;
        currentStaff = null;
    }

    public static Borrower getCurrentBorrower() {
        return currentBorrower;
    }

    public static Staff getCurrentStaff() {
        return currentStaff;
    }

    public static boolean isStaff() {
        return currentStaff != null;
    }

    public static boolean isBorrower() {
        return currentBorrower != null;
    }

    public static String getCurrentUsername() {
        if (currentStaff != null)
            return currentStaff.getName();
        if (currentBorrower != null)
            return currentBorrower.getName();
        return "Guest";
    }

    public static String getCurrentRole() {
        if (currentStaff != null)
            return currentStaff.getRole();
        if (currentBorrower != null)
            return "BORROWER";
        return "GUEST";
    }

    public static boolean register(String username, String password, String email) {
        if (DatabaseService.getInstance().findBorrower(username).isPresent()) {
            return false;
        }
        // Default to Borrower registration
        Borrower newBorrower = new Borrower(UUID.randomUUID().toString(), username, email, password);
        DatabaseService.getInstance().addBorrower(newBorrower);
        return true;
    }
}
