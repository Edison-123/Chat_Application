import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {
    static Map<String,ClientHandler> clients = new ConcurrentHashMap<>();
    static Map<String, Set<ClientHandler>> groups = new ConcurrentHashMap<>();
    public static void main(String[] args) throws IOException {

        try{
            ServerSocket serverSocket = new ServerSocket(9999);
            System.out.println("Server Started..");

            while(true){
                Socket socket = serverSocket.accept();

                ClientHandler handler = new ClientHandler(socket);
                handler.start();    
            }
        }
        catch(Exception e){
            e.printStackTrace();
        }
    }

    static void broadcast(String message, ClientHandler sender) {
        synchronized (clients) {
            for (ClientHandler client : clients.values()) {
                if (client != sender) {
                    client.sendMessage(message);
                }
            }
        }
    }

    static void sendToGroup(String group, String message, ClientHandler sender) {
        Set<ClientHandler> members = groups.get(group);
        if (members != null) {
            for (ClientHandler client : members) {
                if (client != sender) {
                    client.sendMessage(message);
                }
            }
        }
    }
}
