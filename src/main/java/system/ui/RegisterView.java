package system.ui;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import system.services.AuthService;

public class RegisterView {

    public void show(Stage stage) {
        VBox root = new VBox(20);
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("root");

        VBox container = new VBox(15);
        container.setMaxWidth(350);
        container.getStyleClass().add("login-container");
        container.setAlignment(Pos.CENTER);

        Label titleLabel = new Label("Register");
        titleLabel.getStyleClass().add("header-label");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        TextField emailField = new TextField();
        emailField.setPromptText("Email");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        PasswordField confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm Password");

        Button registerButton = new Button("Register");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setOnAction(e -> {
            String username = usernameField.getText();
            String email = emailField.getText();
            String password = passwordField.getText();
            String confirm = confirmPasswordField.getText();

            if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showAlert("Error", "Please fill in all fields.");
                return;
            }

            if (!password.equals(confirm)) {
                showAlert("Error", "Passwords do not match.");
                return;
            }

            if (AuthService.register(username, password, email)) {
                showAlert("Success", "Account created! Please login.");
                new LoginView().show(stage);
            } else {
                showAlert("Error", "Username already exists.");
            }
        });

        Hyperlink loginLink = new Hyperlink("Back to Login");
        loginLink.setOnAction(e -> new LoginView().show(stage));

        container.getChildren().addAll(titleLabel, usernameField, emailField, passwordField, confirmPasswordField,
                registerButton,
                loginLink);
        root.getChildren().add(container);

        Scene scene = new Scene(root, 800, 600);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        stage.setTitle("Register - Borrow System");
        stage.setScene(scene);
        stage.show();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
