package edu.murray.UniLife.network;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.function.Consumer;

//managaes the client socket connection and message transmission
public class ChatClient {
    private final String host;
    private final int port;
    private final String studentId;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private final Consumer<ChatMessage> onMessageReceived;
    private boolean running = false;

    //constructor to make the connection parameters and the incoming message handler
    public ChatClient(String host, int port, String studentId, Consumer<ChatMessage> onMessageReceived) {
        this.host = host;
        this.port = port;
        this.studentId = studentId;
        this.onMessageReceived = onMessageReceived;
    }

    //establishes the socket connection to the chats server and starts the listening thread
    public boolean connect() {
        try {
            socket = new Socket(host, port);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());

            //sends the student ID to register each session with the server
            out.writeObject(studentId);
            out.flush();

            running = true;
            new ListenThread().start();
            return true;
        } catch (IOException e) {
            System.out.println("Could not connect to chat server.");
            return false;
        }
    }

    //serializes and sends a chat message to the designiated recipient through the output stream
    public void sendMessage(String recipientId, String messageBody) {
        if (!running || out == null) return;
        try {
            ChatMessage msg = new ChatMessage(studentId, recipientId, messageBody);
            out.writeObject(msg);
            out.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //disconnects the user from the chat server by closing the socket
    public void disconnect() {
        running = false;
        try {
            if (socket != null) socket.close();
        } catch (IOException ignored) {}
    }

    //thread that continuelly listens for incoming messages from the server
    private class ListenThread extends Thread {
        @Override
        public void run() {
            while (running) {
                try {
                    Object obj = in.readObject();
                    //if the incoming object is a message, it triggers a callback function
                    if (obj instanceof ChatMessage && onMessageReceived != null) {
                        onMessageReceived.accept((ChatMessage) obj);
                    }
                } catch (Exception e) {
                    break;
                }
            }
        }
    }
}