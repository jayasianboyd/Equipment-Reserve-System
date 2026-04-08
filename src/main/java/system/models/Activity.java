package system.models;

import system.models.enums.ActivityStatus;
import system.models.enums.EquipmentCondition;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Activity {
    private String activityID;
    private ActivityStatus status;
    private String userID; // FK to Borrower
    private String equipmentID; // FK to Equipment

    private LocalDateTime requestDate;
    private LocalDateTime scheduledDate;
    private LocalDateTime borrowDate;
    private LocalDate dueDate;
    private LocalDateTime returnDate;

    private EquipmentCondition checkOutCondition;
    private EquipmentCondition checkInCondition;
    private String notes;

    private String approvedBy; // FK to Staff
    private String receivedBy; // FK to Staff

    public Activity(String activityID, String userID, String equipmentID, ActivityStatus status) {
        this.activityID = activityID;
        this.userID = userID;
        this.equipmentID = equipmentID;
        this.status = status;
        this.requestDate = LocalDateTime.now();
    }

    // Getters and Setters
    public String getActivityID() {
        return activityID;
    }

    public ActivityStatus getStatus() {
        return status;
    }

    public void setStatus(ActivityStatus status) {
        this.status = status;
    }

    public String getUserID() {
        return userID;
    }

    public String getEquipmentID() {
        return equipmentID;
    }

    public LocalDateTime getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDateTime requestDate) {
        this.requestDate = requestDate;
    }

    public LocalDateTime getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDateTime scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public LocalDateTime getBorrowDate() {
        return borrowDate;
    }

    public void setBorrowDate(LocalDateTime borrowDate) {
        this.borrowDate = borrowDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDateTime returnDate) {
        this.returnDate = returnDate;
    }

    public EquipmentCondition getCheckOutCondition() {
        return checkOutCondition;
    }

    public void setCheckOutCondition(EquipmentCondition checkOutCondition) {
        this.checkOutCondition = checkOutCondition;
    }

    public EquipmentCondition getCheckInCondition() {
        return checkInCondition;
    }

    public void setCheckInCondition(EquipmentCondition checkInCondition) {
        this.checkInCondition = checkInCondition;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(String approvedBy) {
        this.approvedBy = approvedBy;
    }

    public String getReceivedBy() {
        return receivedBy;
    }

    public void setReceivedBy(String receivedBy) {
        this.receivedBy = receivedBy;
    }
}
