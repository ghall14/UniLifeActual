package edu.murray.UniLife.GUI;

import edu.murray.UniLife.MainFunctions.User;
import edu.murray.UniLife.database.DatabaseHandler;
import edu.murray.UniLife.logic.UserSession;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

//manages the login interface
public class LoginView {
    private final Stage stage;

    //constructor to make the login view with the active stage
    public LoginView(Stage stage) {
        this.stage = stage;
    }

    //builds and returns the scene layout for the login screen
    public Scene createScene() {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));

        Label titleLabel = new Label("UniLife Login");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        //text box for email addresses
        TextField emailField = new TextField();
        emailField.setPromptText("Email Address");
        emailField.setMaxWidth(300);

        //text box for password entry
        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");
        passwordField.setMaxWidth(300);

        Button loginButton = new Button("Sign In");
        loginButton.getStyleClass().add("button-blue");
        loginButton.setMinWidth(150);

        Button registerButton = new Button("Create Account");
        registerButton.setMinWidth(150);

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #e74c3c;");

        //handles the sign in button logic and authentication logic
        loginButton.setOnAction(e -> {
            String email = emailField.getText().trim();
            String pass = passwordField.getText();

            //checks user credentials agaisnt the JSON file
            User user = DatabaseHandler.authenticate(email, pass);
            if (user != null) {
                //sets an active session for the authenticated user
                UserSession.getInstance().setCurrentUser(user);
                //directs the user to the admin dashboard or student dashboard
                if (user.isAdmin()) {
                    stage.setScene(new AdminDashboard(stage).createScene());
                } else {
                    stage.setScene(new StudentDashboard(stage).createScene());
                }
            } else {
                //displays an error message if credentials don't add up
                errorLabel.setText("Invalid email or password.");
            }
        });

        //switches the scene if they decide to register instead
        registerButton.setOnAction(e -> stage.setScene(new RegistrationWizard(stage).createScene()));

        root.getChildren().addAll(titleLabel, emailField, passwordField, loginButton, registerButton, errorLabel);

        Scene scene = new Scene(root, 1280, 720);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setMaximized(true);
        return scene;
    }
}