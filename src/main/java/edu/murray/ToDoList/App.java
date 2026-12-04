package edu.murray.ToDoList;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class App extends Application {

    private final TodoList todoList = new TodoList();

    // Stats labels
    private final Label totalLabel = new Label("0");
    private final Label completedLabel = new Label("0");
    private final Label remainingLabel = new Label("0");

    // UI for the task rows
    private final VBox taskContainer = new VBox(10);

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("To-Do List App");

        // Base VBox settings
        VBox root = new VBox(15);
        root.setPadding(new Insets(15));
        root.setStyle("-fx-background-color: #f4f6f9;");

        // Title settings
        Label titleLabel = new Label("To-Do List");
        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        Label subtitleLabel = new Label("Keep all your tasks in one place");
        subtitleLabel.setStyle("-fx-text-fill: #64748b;");
        
        VBox headerBox = new VBox(5, titleLabel, subtitleLabel);

        // Stats settings
        HBox statsBox = new HBox(15);
        statsBox.getChildren().addAll(
            createStatCard("Total tasks:", totalLabel),
            createStatCard("Completed:", completedLabel),
            createStatCard("Remaining:", remainingLabel)
        );

        // add tasks settings
        Label addSectionLabel = new Label("Add a new task");
        addSectionLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        TextField taskInputField = new TextField();
        taskInputField.setPromptText("Enter task description...");
        taskInputField.setPrefWidth(300);

        Button addTaskButton = new Button("Enter Task");
        //adds hover effects to the button
        String addNormalStyle = "-fx-background-color: #db2777; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6px; -fx-cursor: hand;";
        String addHoverStyle  = "-fx-background-color: #be185d; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6px; -fx-cursor: hand;";

        addTaskButton.setStyle(addNormalStyle);

        // add hover listeners
        addTaskButton.setOnMouseEntered(e -> addTaskButton.setStyle(addHoverStyle));
        addTaskButton.setOnMouseExited(e -> addTaskButton.setStyle(addNormalStyle));

        HBox inputRow = new HBox(10, taskInputField, addTaskButton);

        // handles the "event" of adding tasks
        addTaskButton.setOnAction(e -> {
            String text = taskInputField.getText();
            if (text != null && !text.trim().isEmpty()) {
                Task newTask = new Task(text.trim());
                todoList.addTask(newTask);
                taskInputField.clear();
                refreshUI();
            }
        });

        // Allows the user to press enter to add a task
        taskInputField.setOnAction(e -> addTaskButton.fire());

        VBox addBox = new VBox(8, addSectionLabel, inputRow);

        // Handles how tasks are displayed
        Label tasksSectionLabel = new Label("My Tasks");
        tasksSectionLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        taskContainer.setPadding(new Insets(5));
        ScrollPane scrollPane = new ScrollPane(taskContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(250);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        VBox tasksBox = new VBox(8, tasksSectionLabel, scrollPane);

        //  orders the layout
        root.getChildren().addAll(headerBox, statsBox, addBox, tasksBox);

        Scene scene = new Scene(root, 480, 600);
        primaryStage.setScene(scene);
        primaryStage.show();

        // refreshes the UI on the first run
        refreshUI();
    }

    //styling for stats cards
    private VBox createStatCard(String title, Label valueLabel) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(12));
        card.setPrefWidth(150);
        card.setStyle("-fx-background-color: white; -fx-border-color: #d27cb9; -fx-border-radius: 6; -fx-background-radius: 6;");

        Label titleL = new Label(title);
        titleL.setStyle("-fx-font-size: 11px; -fx-text-fill: #8b647d;");

        valueLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        card.getChildren().addAll(titleL, valueLabel);
        return card;
    }


    //refreshes based on the UI and stats updates to their labels
    private void refreshUI() {
        taskContainer.getChildren().clear();

        for (Task task : todoList.getTasks()) {
            HBox taskRow = new HBox(10);
            taskRow.setPadding(new Insets(8));
            taskRow.setStyle("-fx-background-color: white; -fx-border-color: #d698c5; -fx-border-radius: 4; -fx-alignment: CENTER_LEFT;");

           CheckBox checkBox = new CheckBox(task.getDescription());
                checkBox.setSelected(task.isCompleted());


//has 2 different colors for visibility since white on white dissapears
        if (task.isCompleted()) {
             checkBox.setStyle("-fx-strikethrough: true; -fx-text-fill: #94a3b8;"); 
        } else {
            checkBox.setStyle("-fx-text-fill: #0f172a;"); // Dark text for tasks that aren't done
}

            checkBox.setOnAction(e -> {
                task.setCompleted(checkBox.isSelected());
                refreshUI(); // Refreshs UI each time an action is completed
            });

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            //styling for the delete button + functionality
            Button deleteButton = new Button("Delete");
            String deleteNormalStyle = "-fx-background-color: #fee2e2; -fx-text-fill: #dc2626; -fx-font-size: 11px; -fx-background-radius: 4px; -fx-cursor: hand;";
            String deleteHoverStyle  = "-fx-background-color: #fecaca; -fx-text-fill: #b91c1c; -fx-font-size: 11px; -fx-background-radius: 4px; -fx-cursor: hand;";

            deleteButton.setStyle(deleteNormalStyle);

            // adds hover listeners
            deleteButton.setOnMouseEntered(e -> deleteButton.setStyle(deleteHoverStyle));
            deleteButton.setOnMouseExited(e -> deleteButton.setStyle(deleteNormalStyle));
            
            deleteButton.setOnAction(e -> {
                todoList.removeTask(task);
                refreshUI();
            });

            taskRow.getChildren().addAll(checkBox, spacer, deleteButton);
            taskContainer.getChildren().add(taskRow);
        }

        // update stats labels
        totalLabel.setText(String.valueOf(todoList.getTotalTasks()));
        completedLabel.setText(String.valueOf(todoList.getCompletedTasks()));
        remainingLabel.setText(String.valueOf(todoList.getRemainingTasks()));
    }

    //gives the main method for running
    public static void main(String[] args) {
        launch(args);
    }
}
