package system.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import system.services.AuthService;
import system.services.DatabaseService;

import java.util.List;
import java.util.stream.Collectors;

public class NotificationView {

        public Popup createPopup() {
                Popup popup = new Popup();
                popup.setAutoHide(true);

                VBox layout = new VBox(10);
                layout.setPadding(new Insets(10));
                layout.setStyle(
                                "-fx-background-color: white; -fx-border-color: #ccc; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);");
                layout.setPrefSize(300, 400);

                Label header = new Label("Notifications");
                header.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");

                ListView<String> listView = new ListView<>();
                refreshList(listView);

                Button clearBtn = new Button("Mark all as read");
                clearBtn.setOnAction(e -> {
                        String userId = AuthService.getCurrentRole().equals("ADMIN")
                                        ? AuthService.getCurrentStaff().getStaffID()
                                        : AuthService.getCurrentBorrower().getUserID();

                        DatabaseService.getInstance().getNotifications().stream()
                                        .filter(n -> n.getUserId().equals(userId))
                                        .forEach(n -> n.setRead(true));

                        refreshList(listView);
                });

                layout.getChildren().addAll(header, listView, clearBtn);
                popup.getContent().add(layout);

                return popup;
        }

        private void refreshList(ListView<String> listView) {
                String userId = AuthService.getCurrentRole().equals("ADMIN")
                                ? AuthService.getCurrentStaff().getStaffID()
                                : AuthService.getCurrentBorrower().getUserID();

                List<String> messages = DatabaseService.getInstance().getNotifications().stream()
                                .filter(n -> n.getUserId().equals(userId))
                                .sorted((n1, n2) -> n2.getDate().compareTo(n1.getDate()))
                                .map(n -> (n.isRead() ? "" : "[NEW] ") + n.getMessage() + " ("
                                                + n.getDate().toLocalDate() + ")")
                                .collect(Collectors.toList());

                listView.setItems(FXCollections.observableArrayList(messages));
        }
}
