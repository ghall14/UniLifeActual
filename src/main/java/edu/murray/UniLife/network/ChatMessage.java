package edu.murray.UniLife.network;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

//represents the chat message data object exchanged between thd server
//and clients over network streams / TCP port 5555
public class ChatMessage implements Serializable {
    private static final long serialVersionUID = 1L; //gives a unique identifier so it doesn't freak out
    
    private String senderId;
    private String recipientId;
    private String messageBody;
    private String timestamp;

    //constructor to make the message attributes and automatically make a timestamp
    public ChatMessage(String senderId, String recipientId, String messageBody) {
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.messageBody = messageBody;
        //formats the date and time correctly
        this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    //getters
    public String getSenderId() { return senderId; }
    public String getRecipientId() { return recipientId; }
    public String getMessageBody() { return messageBody; }
    public String getTimestamp() { return timestamp; }

    @Override
    //returns a formatted string of the message containing the sender, timestamp,
    //and contents of the message
    public String toString() {
        return "[" + timestamp + "] " + senderId + ": " + messageBody;
    }
}