package system.services;

import system.models.Activity;
import system.models.Borrower;
import system.models.Equipment;
import system.models.Fine;
import system.models.Notification;
import system.models.Staff;
import system.models.enums.EquipmentCondition;
import system.models.enums.EquipmentStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DatabaseService {
    private static DatabaseService instance;
    private List<Borrower> borrowers = new ArrayList<>();
    private List<Staff> staffMembers = new ArrayList<>();
    private List<Equipment> inventory = new ArrayList<>();
    private List<Activity> activities = new ArrayList<>();
    private List<Fine> fines = new ArrayList<>();
    private List<Notification> notifications = new ArrayList<>();

    private DatabaseService() {
        // Private constructor
    }

    public static DatabaseService getInstance() {
        if (instance == null)
            instance = new DatabaseService();
        return instance;
    }

    public void init() {
        // Seed data
        staffMembers.add(new Staff("1", "Admin User", "admin@system.com", "admin123", "ADMIN"));
        borrowers.add(new Borrower("2", "John Doe", "john@email.com", "user123"));
        borrowers.add(new Borrower("3", "Jane Smith", "jane@email.com", "user123")); // Second user for reservation test

        inventory.add(
                new Equipment("E1", "Laptop Dell XPS", "Laptop", EquipmentCondition.GOOD, EquipmentStatus.AVAILABLE));
        inventory.add(new Equipment("E2", "Projector Sony", "AV", EquipmentCondition.GOOD, EquipmentStatus.BORROWED)); // For
                                                                                                                       // Broken/Fine
                                                                                                                       // test
        inventory.add(new Equipment("E3", "Camera Canon", "Camera", EquipmentCondition.GOOD, EquipmentStatus.BORROWED)); // For
                                                                                                                         // Reservation
                                                                                                                         // test

        // Activity for E3 (Camera) - Borrowed by John, so Jane can reserve it
        Activity act1 = new Activity("A1", "2", "E3", system.models.enums.ActivityStatus.BORROWED);
        act1.setBorrowDate(java.time.LocalDateTime.now().minusDays(1));
        act1.setDueDate(java.time.LocalDate.now().plusDays(2));
        activities.add(act1);

        // Activity for E2 (Projector) - Borrowed by John, overdue (due yesterday)
        Activity act2 = new Activity("A2", "2", "E2", system.models.enums.ActivityStatus.BORROWED);
        act2.setBorrowDate(java.time.LocalDateTime.now().minusDays(5));
        act2.setDueDate(java.time.LocalDate.now().minusDays(1));
        activities.add(act2);
    }

    public List<Staff> getStaffMembers() {
        return staffMembers;
    }

    public List<Borrower> getBorrowers() {
        return borrowers;
    }

    public List<Equipment> getInventory() {
        return inventory;
    }

    public List<Activity> getActivities() {
        return activities;
    }

    public List<Fine> getFines() {
        return fines;
    }

    public List<Notification> getNotifications() {
        return notifications;
    }

    public void addNotification(Notification notification) {
        notifications.add(notification);
    }

    public Optional<Borrower> findBorrower(String username) {
        // Assuming username is used for login, mapping to name or email?
        // Let's assume 'name' or 'email' is the username for now, or add a username
        // field to Borrower/Staff if needed.
        // The diagram has 'name', 'email'. I'll use 'name' as username for simplicity
        // or 'email'.
        // The previous code used 'username'. I'll check if I should add 'username' to
        // the models or use 'email'.
        // The diagram shows 'name', 'email'. I'll use 'email' as the unique identifier
        // for login.
        return borrowers.stream().filter(u -> u.getEmail().equals(username) || u.getName().equals(username))
                .findFirst();
    }

    public Optional<Staff> findStaff(String username) {
        return staffMembers.stream().filter(u -> u.getEmail().equals(username) || u.getName().equals(username))
                .findFirst();
    }

    public void addBorrower(Borrower borrower) {
        borrowers.add(borrower);
    }

    public void addStaff(Staff staff) {
        staffMembers.add(staff);
    }

    public void addActivity(Activity activity) {
        activities.add(activity);
    }
}
