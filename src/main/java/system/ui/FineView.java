package system.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import system.models.Fine;
import system.models.enums.PaymentStatus;
import system.services.AuthService;
import system.services.DatabaseService;

import java.util.List;
import java.util.stream.Collectors;

public class FineView {

    private TableView<Fine> table;

    public Parent getView() {
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(20));
        layout.getStyleClass().add("content-area");

        Label header = new Label("My Fines");
        header.getStyleClass().add("header-label");

        table = new TableView<>();

        TableColumn<Fine, String> reasonCol = new TableColumn<>("Reason");
        reasonCol.setCellValueFactory(new PropertyValueFactory<>("fineReason"));
        reasonCol.setPrefWidth(250);

        TableColumn<Fine, Double> amountCol = new TableColumn<>("Amount (THB)");
        amountCol.setCellValueFactory(new PropertyValueFactory<>("fineAmount"));
        amountCol.setPrefWidth(100);

        TableColumn<Fine, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        statusCol.setPrefWidth(100);

        TableColumn<Fine, Void> actionCol = new TableColumn<>("Action");
        actionCol.setPrefWidth(150);
        actionCol.setCellFactory(param -> new TableCell<>() {
            private final Button payBtn = new Button("Pay Now");

            {
                payBtn.setStyle("-fx-background-color: #2196F3; -fx-text-fill: white;");
                payBtn.setOnAction(event -> {
                    Fine fine = getTableView().getItems().get(getIndex());
                    handlePay(fine);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Fine fine = getTableView().getItems().get(getIndex());
                    if (fine != null && fine.getPaymentStatus() == PaymentStatus.UNPAID) {
                        setGraphic(payBtn);
                    } else {
                        setGraphic(null);
                    }
                }
            }
        });

        table.getColumns().addAll(reasonCol, amountCol, statusCol, actionCol);
        VBox.setVgrow(table, Priority.ALWAYS);

        refreshTable();

        layout.getChildren().addAll(header, table);
        return layout;
    }

    private void refreshTable() {
        // Get fines for current user (via activities)
        String currentUserId = AuthService.getCurrentBorrower().getUserID();

        List<Fine> myFines = DatabaseService.getInstance().getFines().stream()
                .filter(f -> {
                    // Find activity for this fine to check user ID
                    return DatabaseService.getInstance().getActivities().stream()
                            .anyMatch(a -> a.getActivityID().equals(f.getActivityID())
                                    && a.getUserID().equals(currentUserId));
                })
                .collect(Collectors.toList());

        table.setItems(FXCollections.observableArrayList(myFines));
    }

    private void handlePay(Fine fine) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Pay Fine");
        alert.setHeaderText("Confirm Payment");
        alert.setContentText("Pay " + fine.getFineAmount() + " THB?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                fine.setPaymentStatus(PaymentStatus.PAID);

                // Notify all admin staff about the payment
                String borrowerName = AuthService.getCurrentBorrower().getName();
                DatabaseService.getInstance().getStaffMembers().stream()
                        .filter(staff -> "ADMIN".equals(staff.getRole()))
                        .forEach(admin -> {
                            DatabaseService.getInstance().addNotification(new system.models.Notification(
                                    java.util.UUID.randomUUID().toString(),
                                    admin.getStaffID(),
                                    borrowerName + " has paid a fine of " + fine.getFineAmount() + " THB"));
                        });

                Alert success = new Alert(Alert.AlertType.INFORMATION);
                success.setContentText("Payment Successful!");
                success.show();
                refreshTable();
            }
        });
    }
}
