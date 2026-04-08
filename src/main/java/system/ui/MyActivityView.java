package system.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import system.models.Activity;
import system.models.enums.ActivityStatus;
import system.services.AuthService;
import system.services.DatabaseService;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class MyActivityView {

    public Parent getView() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("content-area");

        Label header = new Label("My Activity History");
        header.getStyleClass().add("header-label");

        TableView<Activity> table = new TableView<>();

        TableColumn<Activity, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("activityID"));
        idCol.setPrefWidth(50);

        TableColumn<Activity, String> itemCol = new TableColumn<>("Equipment Name");
        itemCol.setPrefWidth(200);
        itemCol.setCellValueFactory(cellData -> {
            String equipmentID = cellData.getValue().getEquipmentID();
            return new javafx.beans.property.SimpleStringProperty(
                    DatabaseService.getInstance().getInventory().stream()
                            .filter(e -> e.getEquipmentID().equals(equipmentID))
                            .map(system.models.Equipment::getName)
                            .findFirst()
                            .orElse("Unknown (" + equipmentID + ")"));
        });

        TableColumn<Activity, ActivityStatus> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(150);

        TableColumn<Activity, String> dueDateCol = new TableColumn<>("Due Date");
        dueDateCol.setPrefWidth(120);
        dueDateCol.setCellValueFactory(cellData -> {
            Activity a = cellData.getValue();
            if (a.getDueDate() != null) {
                return new javafx.beans.property.SimpleStringProperty(
                        a.getDueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            }
            return new javafx.beans.property.SimpleStringProperty("-");
        });

        TableColumn<Activity, String> dateCol = new TableColumn<>("Date");
        dateCol.setPrefWidth(150);
        dateCol.setCellValueFactory(cellData -> {
            Activity a = cellData.getValue();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            if (a.getBorrowDate() != null) {
                return new javafx.beans.property.SimpleStringProperty(a.getBorrowDate().format(formatter));
            } else if (a.getScheduledDate() != null) {
                return new javafx.beans.property.SimpleStringProperty(a.getScheduledDate().format(formatter));
            }
            return new javafx.beans.property.SimpleStringProperty("-");
        });

        TableColumn<Activity, String> returnDateCol = new TableColumn<>("Returned");
        returnDateCol.setPrefWidth(150);
        returnDateCol.setCellValueFactory(cellData -> {
            Activity a = cellData.getValue();
            if (a.getReturnDate() != null) {
                return new javafx.beans.property.SimpleStringProperty(
                        a.getReturnDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            }
            return new javafx.beans.property.SimpleStringProperty("-");
        });

        table.getColumns().addAll(idCol, itemCol, statusCol, dueDateCol, dateCol, returnDateCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        // Filter for ALL activities belonging to CURRENT USER
        String currentUserId = AuthService.getCurrentBorrower().getUserID();

        List<Activity> myActivities = DatabaseService.getInstance().getActivities().stream()
                .filter(a -> a.getUserID().equals(currentUserId))
                .sorted((a1, a2) -> {
                    // Sort by date descending (handle nulls)
                    java.time.LocalDateTime d1 = a1.getBorrowDate() != null ? a1.getBorrowDate()
                            : a1.getScheduledDate();
                    java.time.LocalDateTime d2 = a2.getBorrowDate() != null ? a2.getBorrowDate()
                            : a2.getScheduledDate();
                    if (d1 == null)
                        return 1;
                    if (d2 == null)
                        return -1;
                    return d2.compareTo(d1);
                })
                .collect(Collectors.toList());

        table.setItems(FXCollections.observableArrayList(myActivities));

        layout.getChildren().addAll(header, table);
        return layout;
    }
}
