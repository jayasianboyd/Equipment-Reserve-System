package system.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import system.models.Activity;
import system.models.enums.ActivityStatus;
import system.services.DatabaseService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

public class AdminLateReturnsView {

    public Parent getView() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("content-area");

        Label header = new Label("Currently Overdue Items");
        header.getStyleClass().add("header-label");

        TableView<Activity> table = new TableView<>();

        TableColumn<Activity, String> userCol = new TableColumn<>("Borrower");
        userCol.setPrefWidth(150);
        userCol.setCellValueFactory(cellData -> {
            String userId = cellData.getValue().getUserID();
            return new javafx.beans.property.SimpleStringProperty(
                    DatabaseService.getInstance().getBorrowers().stream()
                            .filter(b -> b.getUserID().equals(userId))
                            .map(b -> b.getName() + " (" + b.getEmail() + ")")
                            .findFirst()
                            .orElse("Unknown User"));
        });

        TableColumn<Activity, String> equipmentCol = new TableColumn<>("Equipment");
        equipmentCol.setPrefWidth(150);
        equipmentCol.setCellValueFactory(cellData -> {
            String equipmentId = cellData.getValue().getEquipmentID();
            return new javafx.beans.property.SimpleStringProperty(
                    DatabaseService.getInstance().getInventory().stream()
                            .filter(e -> e.getEquipmentID().equals(equipmentId))
                            .map(system.models.Equipment::getName)
                            .findFirst()
                            .orElse("Unknown"));
        });

        TableColumn<Activity, String> dueDateCol = new TableColumn<>("Due Date");
        dueDateCol.setPrefWidth(120);
        dueDateCol.setCellValueFactory(cellData -> {
            if (cellData.getValue().getDueDate() != null) {
                return new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getDueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            }
            return new javafx.beans.property.SimpleStringProperty("-");
        });

        TableColumn<Activity, String> borrowDateCol = new TableColumn<>("Borrowed On");
        borrowDateCol.setPrefWidth(150);
        borrowDateCol.setCellValueFactory(cellData -> {
            if (cellData.getValue().getBorrowDate() != null) {
                return new javafx.beans.property.SimpleStringProperty(
                        cellData.getValue().getBorrowDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            }
            return new javafx.beans.property.SimpleStringProperty("-");
        });

        TableColumn<Activity, String> daysOverdueCol = new TableColumn<>("Days Overdue");
        daysOverdueCol.setPrefWidth(100);
        daysOverdueCol.setCellValueFactory(cellData -> {
            Activity a = cellData.getValue();
            if (a.getDueDate() != null) {
                long daysOverdue = ChronoUnit.DAYS.between(
                        a.getDueDate().atStartOfDay(),
                        LocalDateTime.now());
                if (daysOverdue > 0) {
                    return new javafx.beans.property.SimpleStringProperty(String.valueOf(daysOverdue));
                }
            }
            return new javafx.beans.property.SimpleStringProperty("0");
        });

        table.getColumns().addAll(userCol, equipmentCol, dueDateCol, borrowDateCol, daysOverdueCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        // Filter for CURRENTLY BORROWED items that are overdue
        List<Activity> overdueItems = DatabaseService.getInstance().getActivities().stream()
                .filter(a -> a.getStatus() == ActivityStatus.BORROWED)
                .filter(a -> a.getDueDate() != null)
                .filter(a -> LocalDateTime.now().isAfter(a.getDueDate().atStartOfDay()))
                .sorted((a1, a2) -> {
                    // Sort by due date ascending (most overdue first)
                    if (a1.getDueDate() == null)
                        return 1;
                    if (a2.getDueDate() == null)
                        return -1;
                    return a1.getDueDate().compareTo(a2.getDueDate());
                })
                .collect(Collectors.toList());

        table.setItems(FXCollections.observableArrayList(overdueItems));

        layout.getChildren().addAll(header, table);
        return layout;
    }
}
