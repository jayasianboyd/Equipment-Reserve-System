package system.ui;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import system.services.AuthService;

public class LoginView {

    public void show(Stage stage) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("root");

        VBox container = new VBox(15);
        container.setMaxWidth(350);
        container.getStyleClass().add("login-container");
        container.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Borrow System");
        titleLabel.getStyleClass().add("header-label");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Button loginButton = new Button("Login");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();
            if (AuthService.login(username, password)) {
                new DashboardView().show(stage);
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Login Failed");
                alert.setHeaderText(null);
                alert.setContentText("Invalid username or password.");
                alert.showAndWait();
            }
        });

        Hyperlink registerLink = new Hyperlink("Create an account");
        registerLink.setOnAction(e -> new RegisterView().show(stage));

        container.getChildren().addAll(titleLabel, usernameField, passwordField, loginButton, registerLink);
        root.getChildren().add(container);

        Scene scene = new Scene(root, 800, 600);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        stage.setTitle("Login - Borrow System");
        stage.setScene(scene);
        stage.show();
    }
}
