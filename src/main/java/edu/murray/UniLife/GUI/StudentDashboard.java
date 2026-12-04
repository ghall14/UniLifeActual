package edu.murray.UniLife.GUI;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import edu.murray.UniLife.MainFunctions.Student;
import edu.murray.UniLife.database.DatabaseHandler;
import edu.murray.UniLife.logic.RoommateMatchCalculator;
import edu.murray.UniLife.logic.UserSession;
import edu.murray.UniLife.network.ChatMessage;
import edu.murray.UniLife.network.ChatServer;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

//manages the student dashboard interface displaying the user profiles
public class StudentDashboard {
    private final Stage stage;

    //constructor to make the dashboard an active stage
    public StudentDashboard(Stage stage) {
        this.stage = stage;
    }

    //makes and returns the javaFX scene layout 
    public Scene createScene() {
        //gets the currently authenticated student 
        Student current = (Student) UserSession.getInstance().getCurrentUser();

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        Label welcome = new Label("Welcome, " + current.getPreferredName() + "!");
        welcome.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label dormInfo = new Label("Top Ranked Dorm: " + current.getTopDorm());

        ListView<String> matchListView = new ListView<>();
        //loads all the student records from the JSON
        List<Student> allStudents = DatabaseHandler.loadAllStudents();
        //calculates the compatibility against other stdents
        List<RoommateMatchCalculator.MatchResult> matches = RoommateMatchCalculator.getTopMatches(current, allStudents);

        //gets the offline messages and sets the unread messages ID
        List<ChatMessage> pendingMessages = ChatServer.getAndClearOfflineMessages(current.getStudentId());
        Set<String> unreadSenderIds = new HashSet<>();
        for (ChatMessage msg : pendingMessages) {
            unreadSenderIds.add(msg.getSenderId());
        }

        //populates the list with formatted student matche details and bios
        for (RoommateMatchCalculator.MatchResult match : matches) {
            boolean hasUnread = unreadSenderIds.contains(match.student.getStudentId());
            String notificationBadge = hasUnread ? " [NEW MESSAGE!]" : "";
            String item = String.format("%s (Compatibility: %.1f%%) - Top Dorm: %s\nBio: %s",
                match.student.getPreferredName(),
                match.compatibilityPercentage,
                match.student.getTopDorm(),
                match.student.getBio()
            );
            matchListView.getItems().add(item);
        }

        Button messageButton = new Button("Open Chat with Selected Roommate");
        //button to open a chat window with the selected user
        messageButton.setOnAction(e -> {
            int selectedIdx = matchListView.getSelectionModel().getSelectedIndex();
            if (selectedIdx >= 0) {
                Student selectedRoommate = matches.get(selectedIdx).student;
                new ChatWindow(current, selectedRoommate).start(new Stage());
            }
        });

        Button logoutButton = new Button("Sign Out");
        logoutButton.getStyleClass().add("button-blue");
        //handles the sign out by clearing the session and returning to the login screen
        logoutButton.setOnAction(e -> {
            UserSession.getInstance().clearSession();
            stage.setScene(new LoginView(stage).createScene());
        });

        root.getChildren().addAll(welcome, dormInfo, new Label("Recommended Roommates:"), matchListView, messageButton, logoutButton);
        
        Scene scene = new Scene(root, 1280, 720);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setMaximized(true);
        return scene;
    }
}