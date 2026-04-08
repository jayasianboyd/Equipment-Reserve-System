package system.models;

import system.models.enums.PaymentStatus;

public class Fine {
    private String fineID;
    private String activityID; // FK to Activity
    private double fineAmount;
    private String fineReason;
    private PaymentStatus paymentStatus;

    public Fine(String fineID, String activityID, double fineAmount, String fineReason, PaymentStatus paymentStatus) {
        this.fineID = fineID;
        this.activityID = activityID;
        this.fineAmount = fineAmount;
        this.fineReason = fineReason;
        this.paymentStatus = paymentStatus;
    }

    public String getFineID() {
        return fineID;
    }

    public String getActivityID() {
        return activityID;
    }

    public double getFineAmount() {
        return fineAmount;
    }

    public String getFineReason() {
        return fineReason;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}
