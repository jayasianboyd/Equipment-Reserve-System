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
import system.models.Equipment;
import system.models.enums.ActivityStatus;
import system.models.enums.EquipmentCondition;
import system.models.enums.EquipmentStatus;
import system.services.DatabaseService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class AdminReturnView {

    private TableView<Activity> table;

    public Parent getView() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("content-area");

        Label header = new Label("Process Returns");
        header.getStyleClass().add("header-label");

        table = new TableView<>();

        TableColumn<Activity, String> idCol = new TableColumn<>("Activity ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("activityID"));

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

        TableColumn<Activity, String> itemCol = new TableColumn<>("Equipment");
        itemCol.setPrefWidth(200);
        itemCol.setCellValueFactory(cellData -> {
            String equipmentId = cellData.getValue().getEquipmentID();
            return new javafx.beans.property.SimpleStringProperty(
                    DatabaseService.getInstance().getInventory().stream()
                            .filter(e -> e.getEquipmentID().equals(equipmentId))
                            .map(Equipment::getName)
                            .findFirst()
                            .orElse("Unknown"));
        });

        TableColumn<Activity, Void> actionCol = new TableColumn<>("Action");
        actionCol.setPrefWidth(200);
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button processBtn = new Button("Process");

            {
                processBtn.setOnAction(event -> {
                    Activity activity = getTableView().getItems().get(getIndex());
                    handleProcessReturn(activity);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(processBtn);
                }
            }
        });

        table.getColumns().addAll(userCol, itemCol, actionCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        refreshTable();

        layout.getChildren().addAll(header, table);
        return layout;
    }

    private void refreshTable() {
        List<Activity> pendingReturns = DatabaseService.getInstance().getActivities().stream()
                .filter(a -> a.getStatus() == ActivityStatus.RETURN_PENDING)
                .collect(Collectors.toList());
        table.setItems(FXCollections.observableArrayList(pendingReturns));
    }

    private void handleProcessReturn(Activity activity) {
        // Ask for condition
        List<EquipmentCondition> choices = java.util.Arrays.asList(EquipmentCondition.values());
        ChoiceDialog<EquipmentCondition> dialog = new ChoiceDialog<>(EquipmentCondition.GOOD, choices);
        dialog.setTitle("Process Return");
        dialog.setHeaderText("Verify Equipment Condition");
        dialog.setContentText("Select condition:");

        dialog.showAndWait().ifPresent(condition -> {
            // Update Activity
            activity.setStatus(ActivityStatus.RETURNED);
            activity.setReturnDate(LocalDateTime.now());
            activity.setCheckInCondition(condition);

            // Update Equipment
            Equipment equipment = DatabaseService.getInstance().getInventory().stream()
                    .filter(e -> e.getEquipmentID().equals(activity.getEquipmentID()))
                    .findFirst()
                    .orElse(null);

            if (equipment != null) {
                equipment.setCondition(condition);

                if (condition == EquipmentCondition.DAMAGED) {
                    equipment.setStatus(EquipmentStatus.UNDER_MAINTENANCE);
                } else if (condition == EquipmentCondition.LOST) {
                    equipment.setStatus(EquipmentStatus.LOST);
                } else {
                    // Check for reservations
                    boolean hasReservation = DatabaseService.getInstance().getActivities().stream()
                            .anyMatch(a -> a.getEquipmentID().equals(equipment.getEquipmentID())
                                    && a.getStatus() == ActivityStatus.RESERVED);

                    if (hasReservation) {
                        equipment.setStatus(EquipmentStatus.RESERVED);
                    } else {
                        equipment.setStatus(EquipmentStatus.AVAILABLE);
                    }
                }
            }

            // Calculate Fines
            double totalFine = 0;

            // Overdue Fine
            if (LocalDateTime.now().isAfter(activity.getDueDate().atStartOfDay())) {
                long daysOverdue = java.time.temporal.ChronoUnit.DAYS.between(activity.getDueDate().atStartOfDay(),
                        LocalDateTime.now());
                if (daysOverdue > 0) {
                    totalFine += daysOverdue * 10.0;
                }
            }

            // Damage/Lost Fine
            if (condition == EquipmentCondition.DAMAGED) {
                totalFine += 500.0;
            } else if (condition == EquipmentCondition.LOST) {
                totalFine += 1000.0;
            }

            String notificationMsg = "Your return for item " + activity.getEquipmentID() + " has been processed.";

            if (totalFine > 0) {
                system.models.Fine fine = new system.models.Fine(
                        java.util.UUID.randomUUID().toString(),
                        activity.getActivityID(),
                        totalFine,
                        "Return Fines (Overdue/Damage)",
                        system.models.enums.PaymentStatus.UNPAID);
                DatabaseService.getInstance().getFines().add(fine);

                notificationMsg += " You have been fined " + totalFine + " THB.";
            }

            // Notify User
            DatabaseService.getInstance().addNotification(new system.models.Notification(
                    java.util.UUID.randomUUID().toString(),
                    activity.getUserID(),
                    notificationMsg));

            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setContentText("Return processed. Notification sent to user.");
            success.show();
            refreshTable();
        });
    }
}
