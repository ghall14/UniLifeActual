package edu.murray.UniLife.GUI;

import java.util.List;

import edu.murray.UniLife.MainFunctions.Student;
import edu.murray.UniLife.database.DatabaseHandler;
import edu.murray.UniLife.logic.UserSession;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

//this is all genuinely useless but i commented it anyways
//manages the admin dashbaord interface 
public class AdminDashboard {
    private final Stage stage;

    //constructor to make the dashboard an active stage
    public AdminDashboard(Stage stage) {
        this.stage = stage;
    }

    //builds and returns the scene layout for the admin dashboard view
    public Scene createScene() {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        Label title = new Label("Admin Dashboard - Registered Students");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        //list view of all registered students
        ListView<String> studentListView = new ListView<>();
        List<Student> students = DatabaseHandler.loadAllStudents();

        //formats each student's details and adds them to the list view
        for (Student s : students) {
            String info = String.format("%s (%s) - Email: %s | Top Dorm: %s",
                s.getName(), s.getStudentId(), s.getEmail(), s.getTopDorm());
            studentListView.getItems().add(info);
        }

        //handles the admin sign out by clearing the session
        Button logoutButton = new Button("Sign Out");
        logoutButton.getStyleClass().add("button-blue");
        logoutButton.setOnAction(e -> {
            UserSession.getInstance().clearSession();
            stage.setScene(new LoginView(stage).createScene());
        });

        root.getChildren().addAll(title, studentListView, logoutButton);

        Scene scene = new Scene(root, 650, 450);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setMaximized(true);
        return scene;
    }
}