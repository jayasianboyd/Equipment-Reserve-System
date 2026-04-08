package system.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.stage.Stage;
import system.services.AuthService;

public class DashboardView {

    private BorderPane root;

    public void show(Stage stage) {
        root = new BorderPane();
        root.getStyleClass().add("root");

        // Header
        HBox header = new HBox(20);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header");
        header.setPadding(new Insets(10, 20, 10, 20));

        Label title = new Label("Borrow System");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: white;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Notification Bell
        Button bellBtn = new Button("🔔");
        bellBtn.setStyle(
                "-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 16px; -fx-cursor: hand;");
        bellBtn.setOnAction(e -> {
            NotificationView notificationView = new NotificationView();
            Popup popup = notificationView.createPopup();
            popup.show(stage,
                    bellBtn.localToScreen(bellBtn.getBoundsInLocal()).getMinX() - 250,
                    bellBtn.localToScreen(bellBtn.getBoundsInLocal()).getMaxY());

            // Refresh dashboard to clear badge if needed (simplified, ideally would use an
            // observable or callback)
            show(stage);
        });

        javafx.scene.layout.StackPane bellPane = new javafx.scene.layout.StackPane(bellBtn);

        // Check for unread notifications based on user role
        String currentUserId = "";
        if (AuthService.getCurrentBorrower() != null) {
            currentUserId = AuthService.getCurrentBorrower().getUserID();
        } else if (AuthService.getCurrentStaff() != null) {
            currentUserId = AuthService.getCurrentStaff().getStaffID();
        }

        final String userId = currentUserId;
        boolean hasUnread = system.services.DatabaseService.getInstance().getNotifications().stream()
                .anyMatch(n -> n.getUserId().equals(userId) && !n.isRead());

        if (hasUnread) {
            javafx.scene.shape.Circle badge = new javafx.scene.shape.Circle(5, javafx.scene.paint.Color.RED);
            javafx.scene.layout.StackPane.setAlignment(badge, Pos.TOP_RIGHT);
            javafx.scene.layout.StackPane.setMargin(badge, new Insets(5, 5, 0, 0));
            bellPane.getChildren().add(badge);
        }

        String role = AuthService.getCurrentRole();
        Label userLabel = new Label("Welcome, " + AuthService.getCurrentUsername() + " (" + role + ")");
        userLabel.setStyle("-fx-text-fill: white;");

        Button logoutBtn = new Button("Logout");
        logoutBtn.getStyleClass().add("logout-button");
        logoutBtn.setOnAction(e -> {
            AuthService.logout();
            new LoginView().show(stage);
        });

        header.getChildren().addAll(title, spacer, bellPane, userLabel, logoutBtn);
        root.setTop(header);

        // Sidebar
        VBox sidebar = new VBox(10);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(200);

        Button inventoryBtn = createSidebarButton(role.equals("ADMIN") ? "Manage Inventory" : "Inventory");
        inventoryBtn.setOnAction(e -> showInventory());
        sidebar.getChildren().add(inventoryBtn);

        if ("ADMIN".equals(role)) {
            Button dashboardBtn = createSidebarButton("Dashboard");
            dashboardBtn.setOnAction(e -> root.setCenter(new AdminHomeView().getView()));
            sidebar.getChildren().add(0, dashboardBtn); // Add to top

            Button requestsBtn = createSidebarButton("Manage Requests");
            requestsBtn.setOnAction(e -> root.setCenter(new AdminRequestView().getView()));
            sidebar.getChildren().add(requestsBtn);

            Button returnsBtn = createSidebarButton("Process Returns");
            returnsBtn.setOnAction(e -> root.setCenter(new AdminReturnView().getView()));
            sidebar.getChildren().add(returnsBtn);

            Button lateReturnsBtn = createSidebarButton("Overdue Items");
            lateReturnsBtn.setOnAction(e -> root.setCenter(new AdminLateReturnsView().getView()));
            sidebar.getChildren().add(lateReturnsBtn);
        }

        if (!"ADMIN".equals(role)) { // Show My Borrows for non-admins (Borrowers)
            Button myBorrowsBtn = createSidebarButton("My Borrows");
            myBorrowsBtn.setOnAction(e -> root.setCenter(new MyBorrowsView().getView()));
            sidebar.getChildren().add(myBorrowsBtn);

            Button myActivityBtn = createSidebarButton("My Activity");
            myActivityBtn.setOnAction(e -> root.setCenter(new MyActivityView().getView()));
            sidebar.getChildren().add(myActivityBtn);

            Button myReservationsBtn = createSidebarButton("My Reservations");
            myReservationsBtn.setOnAction(e -> root.setCenter(new MyReservationsView().getView()));
            sidebar.getChildren().add(myReservationsBtn);

            Button myFinesBtn = createSidebarButton("My Fines");
            myFinesBtn.setOnAction(e -> root.setCenter(new FineView().getView()));
            sidebar.getChildren().add(myFinesBtn);
        }

        root.setLeft(sidebar);

        // Initial View
        if ("ADMIN".equals(role)) {
            root.setCenter(new AdminHomeView().getView());
        } else {
            showInventory();
        }

        Scene scene = new Scene(root, 1000, 700);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        stage.setTitle("Dashboard - Borrow System");
        stage.setScene(scene);
        stage.show();
    }

    private Button createSidebarButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("sidebar-button");
        return btn;
    }

    private void showInventory() {
        root.setCenter(new InventoryView().getView());
    }
}
