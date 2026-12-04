package edu.murray.UniLife.GUI;

import java.util.Arrays;
import java.util.regex.Pattern;

import edu.murray.UniLife.MainFunctions.PreferenceProfile;
import edu.murray.UniLife.MainFunctions.Student;
import edu.murray.UniLife.database.DatabaseHandler;
import edu.murray.UniLife.logic.UserSession;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

//manages the multi window interface for student registration
public class RegistrationWizard {
    private final Stage stage;
    private int step = 1;

    //ui controls for step 1, the personal informaitn
    private final TextField nameField = new TextField();
    private final TextField dobField = new TextField();
    private final ComboBox<String> genderBox = new ComboBox<>();
    private final TextField idField = new TextField();
    private final TextField phoneField = new TextField();
    private final TextField emailField = new TextField();
    private final PasswordField passField = new PasswordField();

    //ui controls for step 2, the living preferences
    private final ComboBox<String> bedTimeBox = new ComboBox<>();
    private final ComboBox<String> wakeTimeBox = new ComboBox<>();
    private final ComboBox<String> studyBox = new ComboBox<>();
    private final ComboBox<String> cleanBox = new ComboBox<>();
    private final ComboBox<String> quietBox = new ComboBox<>();
    private final ComboBox<String> snoringBox = new ComboBox<>();
    private final ComboBox<String> visitorBox = new ComboBox<>();
    private final ComboBox<String> sleepHabitBox = new ComboBox<>();
    private final ComboBox<String> musicBox = new ComboBox<>();

    //ui controls for step 3, the online profile
    private final TextField prefNameField = new TextField();
    private final TextArea bioArea = new TextArea();
    private final ComboBox<String> rank1Dorm = new ComboBox<>();
    private final ComboBox<String> rank2Dorm = new ComboBox<>();
    private final ComboBox<String> rank3Dorm = new ComboBox<>();

    //constructor to initialize tbe stage and the selection dropdowns
    public RegistrationWizard(Stage stage) {
        this.stage = stage;
        setupDropdowns();
    }

    //gives the options for all the dropdowns comboboxes accross the whole program
    private void setupDropdowns() {
        genderBox.getItems().addAll("Female", "Male", "Non-Binary", "Prefer not to say");
        genderBox.setPromptText("Select Gender");

        bedTimeBox.getItems().addAll("8 PM", "9 PM", "10 PM", "11 PM", "12 AM", "1 AM");
        wakeTimeBox.getItems().addAll("5 AM", "6 AM", "7 AM", "8 AM", "9 AM", "10 AM");
        studyBox.getItems().addAll("Complete Silence", "Mostly quiet", "Light noise okay", "Music okay", "Much noise okay");
        cleanBox.getItems().addAll("Very clean", "Somewhat clean", "Average", "Messy");
        quietBox.getItems().addAll("No", "Yes");
        snoringBox.getItems().addAll("No", "Yes");
        visitorBox.getItems().addAll("Never", "On occasion", "Frequently", "Overnight visitors");
        sleepHabitBox.getItems().addAll("Heavy sleeper", "Normal", "Light sleeper");
        musicBox.getItems().addAll("Headphones on", "Playing out loud quietly", "Playing out loud loudly");
        
        String[] dorms = {"Blazer Hall", "Holmes Hall", "Lewis Hall"};
        rank1Dorm.getItems().addAll(dorms);
        rank2Dorm.getItems().addAll(dorms);
        rank3Dorm.getItems().addAll(dorms);
        rank1Dorm.setPromptText("1st Choice Dorm");
        rank2Dorm.setPromptText("2nd Choice Dorm");
        rank3Dorm.setPromptText("3rd Choice Dorm");
    }

    //builds the javaFX scene layout based off the current step of the wizard
    public Scene createScene() {
        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));

        //renders the fields based off of the current step your on
        if (step == 1) {
            root.getChildren().addAll(
                new Label("1. Creating Your Account (Personal Info)"),
                nameField, dobField, genderBox, idField, phoneField, emailField, passField
            );
            nameField.setPromptText("Full Name");
            dobField.setPromptText("Birthdate (MM/DD/YYYY)");
            idField.setPromptText("Student ID Number (e.g. M123456)");
            phoneField.setPromptText("Phone Number");
            emailField.setPromptText("Email");
            passField.setPromptText("Password");
        } else if (step == 2) {
            root.getChildren().addAll(
                new Label("2. Choose Your Living Preferences"),
                new Label("Bed Time:"), bedTimeBox,
                new Label("Wake Time:"), wakeTimeBox,
                new Label("Study Environment:"), studyBox,
                new Label("Cleanliness:"), cleanBox,
                new Label("Quiet Living:"), quietBox,
                new Label("Snoring:"), snoringBox,
                new Label("Visitors:"), visitorBox,
                new Label("Sleeping Habits:"), sleepHabitBox,
                new Label("Music Preferences:"), musicBox
            );
        } else if (step == 3) {
            bioArea.setPromptText("Short bio (Max 150 characters)");
            bioArea.setMaxWidth(300);
            bioArea.setMaxHeight(80);
            root.getChildren().addAll(
                new Label("3. Online Profile & Dorm Ranking"),
                prefNameField, new Label("Bio (150 chars max):"), bioArea,
                new Label("Rank Your Dorm Preferences:"),
                rank1Dorm, rank2Dorm, rank3Dorm
            );
            prefNameField.setPromptText("Preferred Name");
        }

        Button nextButton = new Button(step == 3 ? "Complete Registration" : "Next");
        Button backButton = new Button("Back to Login");
        backButton.getStyleClass().add("button-blue");

        //handles the navigation and submission logic
        nextButton.setOnAction(e -> {
            if (step < 3) {
                step++;
                stage.setScene(createScene());
            } else {
                //getters for form controls
                String fullName = nameField.getText().trim();
                String dob = dobField.getText().trim();
                String gender = genderBox.getValue();
                String studentId = idField.getText().trim();
                String phone = phoneField.getText().trim();
                String email = emailField.getText().trim();
                String password = passField.getText();

                StringBuilder errorMsg = new StringBuilder();

                //validates the personal info against the formatting requirements
                if (fullName.isEmpty() || fullName.length() > 30 || Pattern.compile(".*\\d.*").matcher(fullName).find()) {
                    errorMsg.append("• Name must not contain numbers and must be under 30 characters.\n");
                }
                if (dob == null || !dob.matches("^(0[1-9]|1[0-2])/([0-2][0-9]|3[0-1])/\\d{4}$")) {
                    errorMsg.append("• Birthdate must follow strict MM/DD/YYYY format.\n");
                }
                if (gender == null) {
                    errorMsg.append("• Please select a gender from the dropdown.\n");
                }
                if (studentId == null || !studentId.matches("^M\\d{6}$")) {
                    errorMsg.append("• Student ID must start with 'M' followed by 6 numbers (e.g. M123456).\n");
                }
                String digitsOnly = phone.replaceAll("[^0-9]", "");
                if (phone.isEmpty() || digitsOnly.length() > 10 || !phone.matches("[0-9\\-]+")) {
                    errorMsg.append("• Phone number cannot contain letters and must be up to 10 numbers long.\n");
                }
                if (email == null || !email.contains("@") || email.indexOf('@') == 0 || email.indexOf('@') == email.length() - 1) {
                    errorMsg.append("• Email must contain a valid '@' symbol.\n");
                }
                if (password == null || password.isEmpty() || password.length() > 25) {
                    errorMsg.append("• Password cannot be longer than 25 characters.\n");
                }

                //gives the error window if there is validaiton issues
                if (errorMsg.length() > 0) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Registration Validation Error");
                    alert.setHeaderText("Please fix the following issues before continuing:");
                    alert.setContentText(errorMsg.toString());
                    alert.showAndWait();
                } else {
                    Student student = new Student(fullName, dob, gender, phone, email, password, studentId);
                    student.setPreferredName(prefNameField.getText().trim().isEmpty() ? fullName : prefNameField.getText().trim());
                    student.setBio(bioArea.getText());
                    
                    //sets the default dorm rankings if unselected
                    student.setRankedDorms(Arrays.asList(
                        rank1Dorm.getValue() != null ? rank1Dorm.getValue() : "Blazer Hall",
                        rank2Dorm.getValue() != null ? rank2Dorm.getValue() : "Holmes Hall",
                        rank3Dorm.getValue() != null ? rank3Dorm.getValue() : "Lewis Hall"
                    ));

                    //makes the student's preferenceProfile using the comboboxes
                    PreferenceProfile prefs = new PreferenceProfile(
                        bedTimeBox.getSelectionModel().getSelectedIndex(),
                        wakeTimeBox.getSelectionModel().getSelectedIndex(),
                        studyBox.getSelectionModel().getSelectedIndex(),
                        cleanBox.getSelectionModel().getSelectedIndex(),
                        quietBox.getSelectionModel().getSelectedIndex(),
                        snoringBox.getSelectionModel().getSelectedIndex(),
                        visitorBox.getSelectionModel().getSelectedIndex(),
                        sleepHabitBox.getSelectionModel().getSelectedIndex(),
                        musicBox.getSelectionModel().getSelectedIndex()
                    );
                    student.setPreferences(prefs);

                    //saves the new student to the JSON, sets the acitve session, and goes to the student dashboard
                    DatabaseHandler.saveUser(student);
                    UserSession.getInstance().setCurrentUser(student);
                    stage.setScene(new StudentDashboard(stage).createScene());
                }
            }
        });

        backButton.setOnAction(e -> stage.setScene(new LoginView(stage).createScene()));

        root.getChildren().addAll(nextButton, backButton);

        // gives scroll options for when the options are bigger than the page
        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);

        Scene scene = new Scene(scrollPane, 1280, 720);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setMaximized(true);
        return scene;
    }
}