package system;

import javafx.application.Application;
import javafx.stage.Stage;
import system.services.DatabaseService;
import system.ui.LoginView;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Initialize Database
        DatabaseService.getInstance().init();

        // Show Login View
        new LoginView().show(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
