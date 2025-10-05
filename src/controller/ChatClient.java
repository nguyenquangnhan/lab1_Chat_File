package controller;

import model.Message;
import view.ChatView;

import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.util.Scanner;

public class ChatClient {
    private String serverHost = "192.168.56.1"; // đổi nếu chạy trên máy khác
    private int serverPort = 12345;
    private String username;
    private ChatView view;

    public ChatClient(String username) {
        this.username = username;
        this.view = new ChatView();
    }

    public void start() throws IOException {
        Socket socket = new Socket(serverHost, serverPort);
        // stream nhận và gửi dữ liệu
        ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
        ObjectInputStream in = new ObjectInputStream(socket.getInputStream());

        // Thread nhận dữ liệu
        new Thread(() -> {
            try {
                Object obj;
                while ((obj = in.readObject()) != null) {
                    if (obj instanceof Message) {
                        Message msg = (Message) obj;

                        if (msg.isFile()) {
                            //neu là file
                            if (!msg.getSender().equals(username)) {
                                File file = new File("received_" + msg.getFileName());
                                Files.write(file.toPath(), msg.getFileData());
                                view.showSystemMessage(username + " Đã nhận file: " + msg.getFileName()
                                        + " từ " + msg.getSender());
                            }
                        } else {
                            if (!msg.getSender().equals(username)) {
                                view.showMessage(msg.toString());
                            }
                        }
                    }

                }

            } catch (Exception e) {
                view.showSystemMessage("Mất kết nối tới server.");
            }
        }).start();

        // Vòng lặp gửi
        Scanner sc = new Scanner(System.in);
        while (true) {
            String line = sc.nextLine();

            if (line.startsWith("/sendfile")) {
                String[] parts = line.split(" ", 2);
                if (parts.length == 2) {
                    File file = new File(parts[1]);
                    if (file.exists()) {
                        byte[] data = Files.readAllBytes(file.toPath());
                        Message fileMsg = new Message(username, file.getName(), data);
                        out.writeObject(fileMsg);
                        out.flush();
                        view.showSystemMessage(username + " Đã gửi file: " + file.getName());
                    } else {
                        view.showSystemMessage("File không tồn tại!");
                    }
                }
            } else {
                Message msg = new Message(username, line);
                out.writeObject(msg);
                out.flush();
            }
        }
    }
}
