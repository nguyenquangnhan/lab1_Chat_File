import controller.ChatServer;

public class MainServer {
    public static void main(String[] args) throws Exception {
        ChatServer server = new ChatServer();
        server.start();
    }
}
