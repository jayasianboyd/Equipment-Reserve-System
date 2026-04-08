package system.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import system.models.Activity;
import system.models.enums.ActivityStatus;
import system.models.enums.EquipmentStatus;
import system.services.AuthService;
import system.services.DatabaseService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class AdminRequestView {

    private TableView<Activity> table;

    public Parent getView() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("content-area");

        Label header = new Label("Borrow Requests");
        header.getStyleClass().add("header-label");

        table = new TableView<>();

        TableColumn<Activity, String> idCol = new TableColumn<>("Request ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("activityID"));
        idCol.setPrefWidth(100);

        TableColumn<Activity, String> userCol = new TableColumn<>("Borrower");
        userCol.setPrefWidth(150);
        userCol.setCellValueFactory(cellData -> {
            String userId = cellData.getValue().getUserID();
            return new javafx.beans.property.SimpleStringProperty(
                    DatabaseService.getInstance().getBorrowers().stream()
                            .filter(b -> b.getUserID().equals(userId))
                            .map(b -> b.getName())
                            .findFirst()
                            .orElse("Unknown User"));
        });

        TableColumn<Activity, String> equipCol = new TableColumn<>("Equipment");
        equipCol.setPrefWidth(200);
        equipCol.setCellValueFactory(cellData -> {
            String equipmentId = cellData.getValue().getEquipmentID();
            return new javafx.beans.property.SimpleStringProperty(
                    DatabaseService.getInstance().getInventory().stream()
                            .filter(e -> e.getEquipmentID().equals(equipmentId))
                            .map(system.models.Equipment::getName)
                            .findFirst()
                            .orElse("Unknown"));
        });

        TableColumn<Activity, String> dateCol = new TableColumn<>("Requested Return");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        dateCol.setPrefWidth(150);

        TableColumn<Activity, Void> actionCol = new TableColumn<>("Actions");
        actionCol.setPrefWidth(200);
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button approveBtn = new Button("Approve");
            private final Button denyBtn = new Button("Deny");

            {
                approveBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
                denyBtn.setStyle("-fx-background-color: #F44336; -fx-text-fill: white;");

                approveBtn.setOnAction(event -> {
                    Activity activity = getTableView().getItems().get(getIndex());
                    handleApprove(activity);
                });

                denyBtn.setOnAction(event -> {
                    Activity activity = getTableView().getItems().get(getIndex());
                    handleDeny(activity);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox box = new HBox(10, approveBtn, denyBtn);
                    setGraphic(box);
                }
            }
        });

        table.getColumns().addAll(userCol, equipCol, dateCol, actionCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        refreshTable();

        layout.getChildren().addAll(header, table);
        return layout;
    }

    private void refreshTable() {
        List<Activity> pending = DatabaseService.getInstance().getActivities().stream()
                .filter(a -> a.getStatus() == ActivityStatus.PENDING_APPROVAL)
                .collect(Collectors.toList());
        table.setItems(FXCollections.observableArrayList(pending));
    }

    private void handleApprove(Activity activity) {
        activity.setStatus(ActivityStatus.BORROWED);
        activity.setBorrowDate(LocalDateTime.now());
        activity.setApprovedBy(AuthService.getCurrentStaff().getStaffID());

        // Update Equipment Status
        DatabaseService.getInstance().getInventory().stream()
                .filter(e -> e.getEquipmentID().equals(activity.getEquipmentID()))
                .findFirst()
                .ifPresent(e -> e.setStatus(EquipmentStatus.BORROWED));

        // Create Notification
        DatabaseService.getInstance().addNotification(new system.models.Notification(
                java.util.UUID.randomUUID().toString(),
                activity.getUserID(),
                "Your borrow request for item " + activity.getEquipmentID() + " has been APPROVED."));

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText("Request Approved!");
        alert.show();
        refreshTable();
    }

    private void handleDeny(Activity activity) {
        activity.setStatus(ActivityStatus.CANCELLED);

        // Create Notification
        DatabaseService.getInstance().addNotification(new system.models.Notification(
                java.util.UUID.randomUUID().toString(),
                activity.getUserID(),
                "Your borrow request for item " + activity.getEquipmentID() + " has been DENIED."));

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText("Request Denied.");
        alert.show();
        refreshTable();
    }
}
