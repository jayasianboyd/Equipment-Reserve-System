package system.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import system.models.Activity;
import system.models.enums.ActivityStatus;
import system.services.AuthService;
import system.services.DatabaseService;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class MyReservationsView {

    private TableView<Activity> table;

    public Parent getView() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("content-area");

        Label header = new Label("My Reservations");
        header.getStyleClass().add("header-label");

        table = new TableView<>();

        TableColumn<Activity, String> equipmentCol = new TableColumn<>("Equipment");
        equipmentCol.setPrefWidth(200);
        equipmentCol.setCellValueFactory(cellData -> {
            String equipmentId = cellData.getValue().getEquipmentID();
            return new javafx.beans.property.SimpleStringProperty(
                    DatabaseService.getInstance().getInventory().stream()
                            .filter(e -> e.getEquipmentID().equals(equipmentId))
                            .map(system.models.Equipment::getName)
                            .findFirst()
                            .orElse("Unknown"));
        });

        TableColumn<Activity, String> scheduledDateCol = new TableColumn<>("Expected Available");
        scheduledDateCol.setPrefWidth(150);
        scheduledDateCol.setCellValueFactory(cellData -> {
            if (cellData.getValue().getScheduledDate() != null) {
                return new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getScheduledDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            }
            return new javafx.beans.property.SimpleStringProperty("-");
        });

        TableColumn<Activity, String> queuePositionCol = new TableColumn<>("Queue Position");
        queuePositionCol.setPrefWidth(120);
        queuePositionCol.setCellValueFactory(cellData -> {
            Activity currentReservation = cellData.getValue();
            String equipmentId = currentReservation.getEquipmentID();

            // Get all reservations for this equipment, sorted by scheduled date
            List<Activity> reservations = DatabaseService.getInstance().getActivities().stream()
                    .filter(a -> a.getEquipmentID().equals(equipmentId))
                    .filter(a -> a.getStatus() == ActivityStatus.RESERVED)
                    .sorted(Comparator.comparing(Activity::getScheduledDate))
                    .collect(Collectors.toList());

            // Find position
            int position = -1;
            for (int i = 0; i < reservations.size(); i++) {
                if (reservations.get(i).getActivityID().equals(currentReservation.getActivityID())) {
                    position = i + 1;
                    break;
                }
            }

            if (position > 0) {
                return new javafx.beans.property.SimpleStringProperty(position + " of " + reservations.size());
            }
            return new javafx.beans.property.SimpleStringProperty("-");
        });

        TableColumn<Activity, Void> actionCol = new TableColumn<>("Action");
        actionCol.setPrefWidth(150);
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button cancelBtn = new Button("Cancel");

            {
                cancelBtn.setStyle("-fx-background-color: #ff4444; -fx-text-fill: white;");
                cancelBtn.setOnAction(event -> {
                    Activity reservation = getTableView().getItems().get(getIndex());
                    handleCancelReservation(reservation);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(cancelBtn);
                }
            }
        });

        table.getColumns().addAll(equipmentCol, scheduledDateCol, queuePositionCol, actionCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        refreshTable();

        layout.getChildren().addAll(header, table);
        return layout;
    }

    private void refreshTable() {
        String currentUserId = AuthService.getCurrentBorrower().getUserID();

        List<Activity> myReservations = DatabaseService.getInstance().getActivities().stream()
                .filter(a -> a.getUserID().equals(currentUserId))
                .filter(a -> a.getStatus() == ActivityStatus.RESERVED)
                .sorted(Comparator.comparing(Activity::getScheduledDate))
                .collect(Collectors.toList());

        table.setItems(FXCollections.observableArrayList(myReservations));
    }

    private void handleCancelReservation(Activity reservation) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Cancel Reservation");
        confirm.setHeaderText("Confirm Cancellation");
        confirm.setContentText("Are you sure you want to cancel this reservation?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Update status to CANCELLED
                reservation.setStatus(ActivityStatus.CANCELLED);

                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setContentText("Reservation cancelled successfully!");
                success.show();

                refreshTable();
            }
        });
    }
}
