package controller;

import model.Message;
import view.ChatView;

import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {
    private static final int PORT = 12345;
    private static Set<ObjectOutputStream> clientOutputs = new HashSet<>();
    private static ChatView view = new ChatView();

    public void start() throws IOException {
        ServerSocket serverSocket = new ServerSocket(PORT);
        view.showSystemMessage("Server chạy trên cổng " + PORT);

        while (true) {
            Socket socket = serverSocket.accept();
            new Thread(new ClientHandler(socket)).start();
        }
    }

    private static synchronized void broadcast(Message msg) {
        List<ObjectOutputStream> closed = new ArrayList<>();
        for (ObjectOutputStream out : clientOutputs) {
            try {
                out.writeObject(msg);
                out.flush();
            } catch (IOException e) {
                closed.add(out);
            }
        }
        clientOutputs.removeAll(closed);
    }

    static class ClientHandler implements Runnable {
        private Socket socket;
        private ObjectInputStream in;
        private ObjectOutputStream out;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                // mở stream cho socket
                out = new ObjectOutputStream(socket.getOutputStream());
                in = new ObjectInputStream(socket.getInputStream());
                // thêm output vào danh sách chung
                synchronized (clientOutputs) {
                    clientOutputs.add(out);
                }
                // vòng lặp nhận tin nhắn từ client
                Message msg;
                while ((msg = (Message) in.readObject()) != null) {
                    view.showMessage("Server nhận: " + msg);
                    broadcast(msg);
                }
            } catch (Exception e) {
                view.showSystemMessage("Client ngắt kết nối.");
            } finally {
                try { socket.close(); } catch (IOException ignored) {}
                synchronized (clientOutputs) {
                    clientOutputs.remove(out);
                }
            }
        }
    }
}
