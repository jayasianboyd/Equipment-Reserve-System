package system.models;

import java.time.LocalDateTime;

public class Notification {
    private String id;
    private String userId;
    private String message;
    private LocalDateTime date;
    private boolean isRead;

    public Notification(String id, String userId, String message) {
        this.id = id;
        this.userId = userId;
        this.message = message;
        this.date = LocalDateTime.now();
        this.isRead = false;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }
}
