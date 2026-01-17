import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

class ClientHandler extends Thread {

    private Socket socket;
    private DataInputStream dis;
    private DataOutputStream dos;
    private String username;

    private Set<String> myGroups = new HashSet<>();

    ClientHandler(Socket socket) {
        this.socket = socket;
    }

    public void run() {
        try {
            dis = new DataInputStream(socket.getInputStream());
            dos = new DataOutputStream(socket.getOutputStream());

            dos.writeUTF("Enter your user name:");
            username = dis.readUTF();
            saveUserIfNotExists(username);

            joinGroup("general");
            
            System.out.println(username + " joined the chat.");
            ChatServer.clients.put(username, this);
            ChatServer.broadcast(username+" joined the chat",this);


            while (true) {
                String msg = dis.readUTF();

                if (msg.equalsIgnoreCase("exit")) {
                    dos.writeUTF("Disconnected from server.");
                    break;
                }

                if(msg.startsWith("@")){
                    handlePrivateMessage(msg);
                }
                else if (msg.startsWith("/join")) {
                    joinGroup(msg.split(" ")[1]);
                } 
                else if (msg.startsWith("/leave")) {
                    leaveGroup(msg.split(" ")[1]);
                } 
                else if (msg.startsWith("#")) {
                    handleGroupMessage(msg);
                } 
                else{
                    ChatServer.broadcast(username+" : "+msg, this);
                    saveMessage("ALL", "PUBLIC", msg);
                }
            }

        } catch (IOException e) {
            System.out.println(username+" disconnected.");
        } finally {
            ChatServer.clients.remove(username);
            ChatServer.broadcast(username + " left the chat", this);
            closeAll();
        }
    }
    private void closeAll() {
        try {
            dis.close();
            dos.close();
            socket.close();
        } catch (Exception ignored) {}
    }

    private void handlePrivateMessage(String msg) {
        int spaceIndex = msg.indexOf(" ");

        if (spaceIndex == -1) {
            sendMessage("Invalid private message format");
            return;
        }

        String targetUser = msg.substring(1, spaceIndex);
        String content = msg.substring(spaceIndex + 1);

        ClientHandler receiver = ChatServer.clients.get(targetUser);

        if (receiver != null) {
            receiver.sendMessage("[Private] " + username + ": " + content);
            saveMessage(targetUser, "PRIVATE", content);
        } else {
            sendMessage("User '" + targetUser + "' not online");
            saveMessage(targetUser, "PRIVATE", content);
        }
    }

     private void handleGroupMessage(String msg) {
        int space = msg.indexOf(" ");
        if (space == -1) return;

        String group = msg.substring(1, space);
        String content = msg.substring(space + 1);

        if (!myGroups.contains(group)) {
            sendMessage("You are not in group #" + group);
            saveMessage(group, "GROUP", content);
            return;
        }

        ChatServer.sendToGroup(group,
                "[#" + group + "] " + username + ": " + content,
                this);
    }

    private void joinGroup(String group) {
        ChatServer.groups
                .computeIfAbsent(group, g -> ConcurrentHashMap.newKeySet())
                .add(this);

        myGroups.add(group);
        sendMessage("Joined group #" + group);
    }

    private void leaveGroup(String group) {
        Set<ClientHandler> members = ChatServer.groups.get(group);
        if (members != null) {
            members.remove(this);
        }
        myGroups.remove(group);
        sendMessage("Left group #" + group);
    }

    void sendMessage(String message) {
        try {
            dos.writeUTF(message);
        } catch (Exception ignored) {}
    }

    private void cleanup() {
        ChatServer.clients.remove(username);
        for (String g : myGroups) {
            Set<ClientHandler> members = ChatServer.groups.get(g);
            if (members != null) members.remove(this);
        }
        ChatServer.broadcast(username + " left the chat", this);
        try {
            socket.close();
        } catch (Exception ignored) {}
    }

    private void saveUserIfNotExists(String username) {
        String sql = "INSERT IGNORE INTO users(username) VALUES(?)";
        try (var con = DBUtil.getConnection();
             var ps = con.prepareStatement(sql)) {
    
            ps.setString(1, username);
            ps.executeUpdate();
    
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void saveMessage(String receiver, String type, String content) {
        String sql =
            "INSERT INTO messages(sender, receiver, type, content) VALUES(?,?,?,?)";
    
        try (var con = DBUtil.getConnection();
             var ps = con.prepareStatement(sql)) {
    
            ps.setString(1, username);
            ps.setString(2, receiver);
            ps.setString(3, type);
            ps.setString(4, content);
            ps.executeUpdate();
    
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

