import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.geometry.Insets;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;

public class ChatClientFX extends Application {

    private DataInputStream dis;
    private DataOutputStream dos;

    private TextArea chatArea;
    private TextField messageField;
    private TextField targetField;
    private ComboBox<String> modeBox;

    @Override
    public void start(Stage stage) {

        chatArea = new TextArea();
        chatArea.setEditable(false);
        chatArea.setWrapText(true);

        // Message type selector
        modeBox = new ComboBox<>();
        modeBox.getItems().addAll("Public", "Private", "Group");
        modeBox.setValue("Public");

        // Target (username / group)
        targetField = new TextField();
        targetField.setPromptText("Username / Group");
        targetField.setDisable(true);

        // Enable target field only when needed
        modeBox.setOnAction(e -> {
            String mode = modeBox.getValue();
            targetField.setDisable(mode.equals("Public"));
        });

        messageField = new TextField();
        messageField.setPromptText("Enter message");

        Button sendButton = new Button("Send");

        sendButton.setOnAction(e -> sendMessage());
        messageField.setOnAction(e -> sendMessage());

        HBox topBox = new HBox(10, modeBox, targetField);
        HBox bottomBox = new HBox(10, messageField, sendButton);

        VBox root = new VBox(10, chatArea, topBox, bottomBox);
        root.setPadding(new Insets(10));

        stage.setTitle("Chat Client");
        stage.setScene(new Scene(root, 500, 400));
        stage.show();

        connectToServer();
    }

    private void connectToServer() {
        try {
            Socket socket = new Socket("localhost", 9999);
            dis = new DataInputStream(socket.getInputStream());
            dos = new DataOutputStream(socket.getOutputStream());

            // Username dialog
            String prompt = dis.readUTF();
            TextInputDialog dialog = new TextInputDialog();
            dialog.setHeaderText(prompt);
            String username = dialog.showAndWait().orElse("User");

            dos.writeUTF(username);

            // Receive messages
            new Thread(() -> {
                try {
                    while (true) {
                        String msg = dis.readUTF();
                        Platform.runLater(() ->
                                chatArea.appendText(msg + "\n")
                        );
                    }
                } catch (Exception e) {
                    Platform.runLater(() ->
                            chatArea.appendText("Disconnected from server\n")
                    );
                }
            }).start();

        } catch (Exception e) {
            chatArea.appendText("Unable to connect to server\n");
        }
    }

    private void sendMessage() {
        try {
            String message = messageField.getText();
            if (message.isEmpty()) return;

            String mode = modeBox.getValue();
            String target = targetField.getText();

            if (mode.equals("Private")) {
                if (target.isEmpty()) {
                    chatArea.appendText("Enter username for private chat\n");
                    return;
                }
                dos.writeUTF("@" + target + " " + message);
            }
            else if (mode.equals("Group")) {
                if (target.isEmpty()) {
                    chatArea.appendText("Enter group name\n");
                    return;
                }
                dos.writeUTF("#" + target + " " + message);
            }
            else {
                dos.writeUTF(message);
            }

            messageField.clear();

        } catch (Exception e) {
            chatArea.appendText("Failed to send message\n");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
