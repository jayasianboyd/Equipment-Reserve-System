package system.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import system.models.enums.ActivityStatus;
import system.services.DatabaseService;

public class AdminHomeView {

    public Parent getView() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("content-area");

        Label header = new Label("Admin Dashboard");
        header.getStyleClass().add("header-label");

        // Statistics Grid
        GridPane statsGrid = new GridPane();
        statsGrid.setHgap(20);
        statsGrid.setVgap(20);

        // 1. Total Users
        int totalUsers = DatabaseService.getInstance().getBorrowers().size();
        statsGrid.add(createStatCard("Total Users", String.valueOf(totalUsers), "#2196F3"), 0, 0);

        // 2. Active Borrows
        long activeBorrows = DatabaseService.getInstance().getActivities().stream()
                .filter(a -> a.getStatus() == ActivityStatus.BORROWED)
                .count();
        statsGrid.add(createStatCard("Active Borrows", String.valueOf(activeBorrows), "#4CAF50"), 1, 0);

        // 3. Pending Requests
        long pendingRequests = DatabaseService.getInstance().getActivities().stream()
                .filter(a -> a.getStatus() == ActivityStatus.PENDING_APPROVAL)
                .count();
        statsGrid.add(createStatCard("Pending Requests", String.valueOf(pendingRequests), "#FF9800"), 0, 1);

        // 4. Overdue Items
        long overdueItems = DatabaseService.getInstance().getActivities().stream()
                .filter(a -> a.getStatus() == ActivityStatus.BORROWED &&
                        java.time.LocalDateTime.now().isAfter(a.getDueDate().atStartOfDay()))
                .count();
        statsGrid.add(createStatCard("Overdue Items", String.valueOf(overdueItems), "#F44336"), 1, 1);

        layout.getChildren().addAll(header, statsGrid);
        return layout;
    }

    private VBox createStatCard(String title, String value, String colorHex) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20));
        card.setPrefSize(200, 150);
        card.setStyle("-fx-background-color: " + colorHex
                + "; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);");
        card.setAlignment(Pos.CENTER);

        Label valueLabel = new Label(value);
        valueLabel.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: white;");

        card.getChildren().addAll(valueLabel, titleLabel);
        return card;
    }
}
