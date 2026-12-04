package edu.murray.UniLife.network;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

//manages the multi-threaded socket connections and messages for students
public class ChatServer {
    private static final int PORT = 5555;
    //putting data structures to use
    private static final Map<String, ObjectOutputStream> activeClients = new ConcurrentHashMap<>();

    //terminal output + serverSocket initialization and listening loop
    public static void main(String[] args) {
        System.out.println("UniLife Chat Server started on port " + PORT + "...");
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (true) {
                //accepts incoming connections and makes a new handler thread for each connection
                Socket socket = serverSocket.accept();
                new ClientHandler(socket).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //handles the individual user communication threads at the same time
    public static class ClientHandler extends Thread {
        private final Socket socket;
        private String studentId;
        private ObjectInputStream in;
        private ObjectOutputStream out;

        public ClientHandler(Socket socket) {
            this.socket = socket;
        }

        
        @Override
        public void run() {
            try {
                //makes object streams for network communication
                out = new ObjectOutputStream(socket.getOutputStream());
                in = new ObjectInputStream(socket.getInputStream());

                //reads the connected user's ID and registers them as an "active client"
                this.studentId = (String) in.readObject();
                activeClients.put(studentId, out);
                System.out.println("Student Connected: " + studentId);

                //delivers offline messages / whenever switching over accounts
                deliverOfflineMessages(studentId, out);

                //always listens for incoming objects from the clinet data
                Object obj;
                while ((obj = in.readObject()) != null) {
                    if (obj instanceof ChatMessage) {
                        routeMessage((ChatMessage) obj);
                    }
                }
            } catch (Exception e) {
                System.out.println("Student disconnected: " + studentId);
            } finally {
                //cleans up the active clinet "mao" and closes the socket upon disconnecting
                if (studentId != null) {
                    activeClients.remove(studentId);
                }
                try { socket.close(); } catch (IOException ignored) {}
            }
        }
    }

    //put into place for "offline" messages so another user doesn't need to be actively
    //connected in order to recieve the message
    private static void deliverOfflineMessages(String studentId, ObjectOutputStream out) {
        List<ChatMessage> offlineMsgs = getAndClearOfflineMessages(studentId);
        try {
            for (ChatMessage msg : offlineMsgs) {
                out.writeObject(msg);
                out.reset(); 
                out.flush();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    //routes chat messages to online recievers or saves them offline in a txt
    private static void routeMessage(ChatMessage msg) {
        ObjectOutputStream recipientOut = activeClients.get(msg.getRecipientId());
        if (recipientOut != null) {
            try {
                recipientOut.writeObject(msg);
                recipientOut.reset(); 
                recipientOut.flush();
            } catch (IOException e) {
                saveOfflineMessage(msg);
            }
        } else {
            saveOfflineMessage(msg);
        }
    }

    //more of the code for the local text file if offline
    private static synchronized void saveOfflineMessage(ChatMessage msg) {
        String filename = "offline_messages_" + msg.getRecipientId() + ".txt";
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(filename), StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(msg.getTimestamp() + "|" + msg.getSenderId() + "|" + msg.getMessageBody());
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    //retrieves the offline messages and saves them for the correct matching student ID
    public static List<ChatMessage> getAndClearOfflineMessages(String studentId) {
        List<ChatMessage> messages = new ArrayList<>();
        Path path = Paths.get("offline_messages_" + studentId + ".txt");
        if (!Files.exists(path)) return messages;

        try {
            List<String> lines = Files.readAllLines(path);
            for (String line : lines) {
                String[] parts = line.split("\\|", 3);
                if (parts.length == 3) {
                    messages.add(new ChatMessage(parts[1], studentId, parts[2]));
                }
            }
            Files.delete(path);
        } catch (IOException e) {
            e.printStackTrace();
        }
        return messages;
    }
}