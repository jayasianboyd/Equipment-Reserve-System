package system.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import system.models.Equipment;
import system.models.enums.ActivityStatus;
import system.models.enums.EquipmentStatus;
import system.services.DatabaseService;

import java.util.List;
import java.util.stream.Collectors;

public class MyBorrowsView {

    public Parent getView() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("content-area");

        Label header = new Label("My Borrows");
        header.getStyleClass().add("header-label");

        TableView<Equipment> table = new TableView<>();

        TableColumn<Equipment, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(200);

        TableColumn<Equipment, String> catCol = new TableColumn<>("Type");
        catCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        catCol.setPrefWidth(150);

        TableColumn<Equipment, Void> actionCol = new TableColumn<>("Action");
        actionCol.setPrefWidth(150);
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("Return");

            {
                btn.setOnAction(event -> {
                    Equipment equipment = getTableView().getItems().get(getIndex());
                    handleReturn(equipment);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(btn);
                }
            }
        });

        table.getColumns().addAll(nameCol, catCol, actionCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        // Filter for borrowed items belonging to CURRENT USER
        String currentUserId = system.services.AuthService.getCurrentBorrower().getUserID();

        List<Equipment> myItems = DatabaseService.getInstance().getActivities().stream()
                .filter(a -> a.getUserID().equals(currentUserId) && a.getStatus() == ActivityStatus.BORROWED)
                .map(a -> {
                    // Find the equipment for this activity
                    return DatabaseService.getInstance().getInventory().stream()
                            .filter(e -> e.getEquipmentID().equals(a.getEquipmentID()))
                            .findFirst()
                            .orElse(null);
                })
                .filter(java.util.Objects::nonNull)
                .collect(Collectors.toList());

        table.setItems(FXCollections.observableArrayList(myItems));

        layout.getChildren().addAll(header, table);
        return layout;
    }

    private void handleReturn(Equipment equipment) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Return Equipment");
        alert.setHeaderText("Confirm Return Request");
        alert.setContentText(
                "Are you ready to return " + equipment.getName() + "?\nAn admin will verify the condition.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Find active borrow activity
                DatabaseService.getInstance().getActivities().stream()
                        .filter(a -> a.getEquipmentID().equals(equipment.getEquipmentID())
                                && a.getStatus() == ActivityStatus.BORROWED)
                        .findFirst()
                        .ifPresent(a -> {
                            a.setStatus(ActivityStatus.RETURN_PENDING);

                            Alert success = new Alert(Alert.AlertType.INFORMATION);
                            success.setContentText("Return request submitted! Please return the item to the counter.");
                            success.show();

                            // Refresh table
                            getView(); // Ideally verify if this refreshes or if we need to call refreshTable logic
                        });
            }
        });
    }
}
