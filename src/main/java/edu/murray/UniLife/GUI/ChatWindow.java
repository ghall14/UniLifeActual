package edu.murray.UniLife.GUI;

import java.util.List;

import edu.murray.UniLife.MainFunctions.Student;
import edu.murray.UniLife.network.ChatClient;
import edu.murray.UniLife.network.ChatMessage;
import edu.murray.UniLife.network.ChatServer;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

//manages the javaFX chat window itnerface for 2 students
public class ChatWindow {
    private final Student sender;
    private final Student recipient;
    private ChatClient chatClient;
    private final ListView<String> chatBox = new ListView<>();

    //constructor to make the chat window with sender and recipient profiles
    public ChatWindow(Student sender, Student recipient) {
        this.sender = sender;
        this.recipient = recipient;
    }

    //makes and displays the current chat window stage as well as the ui controls
    public void start(Stage stage) {
        stage.setTitle("Chat with " + recipient.getPreferredName());

        VBox root = new VBox(10);
        root.setPadding(new Insets(15));

        //loads any offline messages stored while the sender was not connected
        List<ChatMessage> offlineMsgs = ChatServer.getAndClearOfflineMessages(sender.getStudentId());
        for (ChatMessage m : offlineMsgs) {
            chatBox.getItems().add("[" + m.getTimestamp() + "] " + m.getSenderId() + ": " + m.getMessageBody());
        }

        TextField inputField = new TextField();
        inputField.setPromptText("Type a message...");

        Button sendButton = new Button("Send");

        //makes a new chatClient socket conneciton and incoming message handler
        chatClient = new ChatClient("localhost", 5555, sender.getStudentId(), incoming -> {
            //filters the incoming messages to only display the ones from active participants
            if (incoming.getSenderId().equals(recipient.getStudentId())) {
                //make sure that UI updates occur safely on the javaFX app thread
                javafx.application.Platform.runLater(() -> {
                    chatBox.getItems().add("[" + incoming.getTimestamp() + "] " + incoming.getSenderId() + ": " + incoming.getMessageBody());
                });
            }
        });
        //establishes the connection to the chat server
        chatClient.connect();

        //makes the action handler for sending messages when the sen button is clicked
        sendButton.setOnAction(e -> {
            String text = inputField.getText().trim();
            if (!text.isEmpty()) {
                chatClient.sendMessage(recipient.getStudentId(), text);
                chatBox.getItems().add("[Just Now] You: " + text);
                inputField.clear();
            }
        });

        root.getChildren().addAll(new Label("Messaging: " + recipient.getPreferredName()), chatBox, inputField, sendButton);
        
        Scene scene = new Scene(root, 400, 400);
        scene.getStylesheets().add(getClass().getResource("/style.css").toExternalForm());
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();

        //makes sure that the network client is disconnected from the chat when it is closed
        stage.setOnCloseRequest(e -> chatClient.disconnect());
    }
}