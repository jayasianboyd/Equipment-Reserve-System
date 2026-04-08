package system.ui;

import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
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
import system.services.AuthService;
import system.services.DatabaseService;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import java.util.UUID;

public class InventoryView {

    private TableView<Equipment> table;
    private FilteredList<Equipment> filteredData;

    public Parent getView() {
        boolean isAdmin = "ADMIN".equals(AuthService.getCurrentRole());

        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("content-area");

        // Header
        Label header = new Label(isAdmin ? "Manage Inventory" : "Equipment Inventory");
        header.getStyleClass().add("header-label");

        // Search and Filter
        HBox controls = new HBox(10);
        TextField searchField = new TextField();
        searchField.setPromptText("Search equipment...");
        searchField.setPrefWidth(300);

        ComboBox<String> categoryFilter = new ComboBox<>();
        categoryFilter.getItems().addAll("All", "Laptop", "AV", "Camera");
        categoryFilter.setValue("All");

        controls.getChildren().addAll(searchField, categoryFilter);

        if (isAdmin) {
            Button addBtn = new Button("Add Equipment");
            addBtn.getStyleClass().add("action-button");
            addBtn.setOnAction(e -> showAddDialog());
            controls.getChildren().add(addBtn);
        }

        // Table
        table = new TableView<>();

        TableColumn<Equipment, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(200);

        TableColumn<Equipment, String> catCol = new TableColumn<>("Type");
        catCol.setCellValueFactory(new PropertyValueFactory<>("type"));
        catCol.setPrefWidth(150);

        TableColumn<Equipment, EquipmentStatus> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(150);
        statusCol.setCellFactory(column -> new TableCell<Equipment, EquipmentStatus>() {
            @Override
            protected void updateItem(EquipmentStatus item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item.toString());
                    if (item == EquipmentStatus.AVAILABLE) {
                        setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    }
                }
            }
        });

        TableColumn<Equipment, Void> actionCol = new TableColumn<>("Action");
        actionCol.setPrefWidth(150);
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button();

            {
                btn.setOnAction(event -> {
                    Equipment equipment = getTableView().getItems().get(getIndex());
                    if (isAdmin) {
                        handleDelete(equipment);
                    } else {
                        if (equipment.getStatus() == EquipmentStatus.AVAILABLE) {
                            handleRequestBorrow(equipment);
                        } else if (equipment.getStatus() == EquipmentStatus.BORROWED) {
                            handleReserve(equipment);
                        }
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Equipment equipment = getTableView().getItems().get(getIndex());
                    if (isAdmin) {
                        btn.setText("Delete");
                        btn.setDisable(false);
                        btn.setStyle("-fx-background-color: #ff4444; -fx-text-fill: white;");
                    } else {
                        if (equipment.getStatus() == EquipmentStatus.AVAILABLE) {
                            btn.setText("Request Borrow");
                            btn.setDisable(false);
                            btn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
                        } else if (equipment.getStatus() == EquipmentStatus.BORROWED) {
                            btn.setText("Reserve");
                            btn.setDisable(false);
                            btn.setStyle("-fx-background-color: #FF9800; -fx-text-fill: white;");
                        } else if (equipment.getStatus() == EquipmentStatus.UNDER_MAINTENANCE) {
                            btn.setText("Maintenance");
                            btn.setDisable(true);
                            btn.setStyle("-fx-background-color: #9E9E9E; -fx-text-fill: white;");
                        } else if (equipment.getStatus() == EquipmentStatus.LOST) {
                            btn.setText("Lost");
                            btn.setDisable(true);
                            btn.setStyle("-fx-background-color: #616161; -fx-text-fill: white;");
                        } else {
                            btn.setText("Unavailable");
                            btn.setDisable(true);
                            btn.setStyle("");
                        }
                    }
                    setGraphic(btn);
                }
            }
        });

        table.getColumns().addAll(nameCol, catCol, statusCol, actionCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        // Data & Filtering
        filteredData = new FilteredList<>(
                FXCollections.observableArrayList(DatabaseService.getInstance().getInventory()), p -> true);

        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateFilter(filteredData, newValue, categoryFilter.getValue());
        });

        categoryFilter.valueProperty().addListener((obs, oldVal, newVal) -> {
            updateFilter(filteredData, searchField.getText(), newVal);
        });

        table.setItems(filteredData);

        layout.getChildren().addAll(header, controls, table);
        return layout;
    }

    private void updateFilter(FilteredList<Equipment> data, String searchText, String category) {
        data.setPredicate(equipment -> {
            boolean matchesSearch = (searchText == null || searchText.isEmpty()) ||
                    equipment.getName().toLowerCase().contains(searchText.toLowerCase());
            boolean matchesCategory = (category == null || category.equals("All")) ||
                    equipment.getType().equals(category);
            return matchesSearch && matchesCategory;
        });
    }

    private void handleRequestBorrow(Equipment equipment) {
        Dialog<LocalDate> dialog = new Dialog<>();
        dialog.setTitle("Request Borrow");
        dialog.setHeaderText("Select Return Date (Max 7 days)");

        ButtonType confirmButtonType = new ButtonType("Request", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(confirmButtonType, ButtonType.CANCEL);

        VBox content = new VBox(10);
        DatePicker datePicker = new DatePicker();
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                LocalDate today = LocalDate.now();
                setDisable(empty || date.isBefore(today.plusDays(1)) || date.isAfter(today.plusDays(7)));
            }
        });
        datePicker.setValue(LocalDate.now().plusDays(1));

        content.getChildren().addAll(new Label("Return Date:"), datePicker);
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == confirmButtonType) {
                return datePicker.getValue();
            }
            return null;
        });

        Optional<LocalDate> result = dialog.showAndWait();

        result.ifPresent(returnDate -> {
            long days = ChronoUnit.DAYS.between(LocalDate.now(), returnDate);
            if (days > 7 || days < 1) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setContentText("Invalid duration. Must be 1-7 days.");
                alert.show();
                return;
            }

            // Create Activity
            Activity activity = new Activity(
                    UUID.randomUUID().toString(),
                    AuthService.getCurrentBorrower().getUserID(), // Assuming Borrower is logged in
                    equipment.getEquipmentID(),
                    ActivityStatus.PENDING_APPROVAL);
            activity.setDueDate(returnDate);

            DatabaseService.getInstance().addActivity(activity);

            // Notify all admin staff about the new request
            String borrowerName = AuthService.getCurrentBorrower().getName();
            String equipmentName = equipment.getName();
            DatabaseService.getInstance().getStaffMembers().stream()
                    .filter(staff -> "ADMIN".equals(staff.getRole()))
                    .forEach(admin -> {
                        DatabaseService.getInstance().addNotification(new system.models.Notification(
                                java.util.UUID.randomUUID().toString(),
                                admin.getStaffID(),
                                "New borrow request from " + borrowerName + " for " + equipmentName));
                    });

            Alert success = new Alert(Alert.AlertType.INFORMATION);
            success.setContentText("Borrow request sent! Waiting for admin approval.");
            success.show();
        });
    }

    private void handleReserve(Equipment equipment) {
        // Find the current active borrow for this equipment
        Optional<Activity> activeBorrow = DatabaseService.getInstance().getActivities().stream()
                .filter(a -> a.getEquipmentID().equals(equipment.getEquipmentID()) &&
                        a.getStatus() == ActivityStatus.BORROWED)
                .findFirst();

        if (activeBorrow.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setContentText("Error: Could not find active borrow record.");
            alert.show();
            return;
        }

        Activity currentLoan = activeBorrow.get();

        // Check if current user is the one borrowing it
        if (currentLoan.getUserID().equals(AuthService.getCurrentBorrower().getUserID())) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("You are currently borrowing this item.");
            alert.show();
            return;
        }

        LocalDate availableDate = currentLoan.getDueDate();

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Reserve Equipment");
        alert.setHeaderText("Confirm Reservation");
        alert.setContentText("This item is expected to be returned on " + availableDate +
                ".\nDo you want to reserve it for this date?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Create Reservation Activity
                Activity reservation = new Activity(
                        UUID.randomUUID().toString(),
                        AuthService.getCurrentBorrower().getUserID(),
                        equipment.getEquipmentID(),
                        ActivityStatus.RESERVED);
                reservation.setScheduledDate(availableDate.atStartOfDay());

                DatabaseService.getInstance().addActivity(reservation);

                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setContentText("Reservation placed successfully!");
                success.show();
            }
        });
    }

    private void handleDelete(Equipment equipment) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Equipment");
        alert.setHeaderText("Confirm Delete");
        alert.setContentText("Are you sure you want to delete: " + equipment.getName() + "?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                DatabaseService.getInstance().getInventory().remove(equipment);
                ((javafx.collections.ObservableList<Equipment>) filteredData.getSource()).remove(equipment);

                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setContentText("Deleted successfully!");
                success.show();
            }
        });
    }

    private void showAddDialog() {
        Dialog<Equipment> dialog = new Dialog<>();
        dialog.setTitle("Add New Equipment");
        dialog.setHeaderText("Enter equipment details");

        ButtonType loginButtonType = new ButtonType("Add", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(loginButtonType, ButtonType.CANCEL);

        VBox content = new VBox(10);
        TextField nameField = new TextField();
        nameField.setPromptText("Name");
        TextField catField = new TextField();
        catField.setPromptText("Type");

        content.getChildren().addAll(new Label("Name:"), nameField, new Label("Type:"), catField);
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == loginButtonType) {
                return new Equipment(
                        java.util.UUID.randomUUID().toString(),
                        nameField.getText(),
                        catField.getText(),
                        EquipmentCondition.GOOD,
                        EquipmentStatus.AVAILABLE);
            }
            return null;
        });

        Optional<Equipment> result = dialog.showAndWait();

        result.ifPresent(equipment -> {
            DatabaseService.getInstance().getInventory().add(equipment);
            ((javafx.collections.ObservableList<Equipment>) filteredData.getSource()).add(equipment);
        });
    }
}
