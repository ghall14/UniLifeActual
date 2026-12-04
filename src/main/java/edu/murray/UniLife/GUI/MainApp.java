package edu.murray.UniLife.GUI;

import javafx.application.Application;
import javafx.stage.Stage;

//serves as the main pom.xml entry point
public class MainApp extends Application {
    @Override
    //sets the primary starting stage and sets the loginview
    public void start(Stage primaryStage) {
        primaryStage.setTitle("UniLife - Dorm & Roommate Matching");
        primaryStage.setScene(new LoginView(primaryStage).createScene());
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}