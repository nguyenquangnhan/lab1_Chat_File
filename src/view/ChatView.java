package view;

public class ChatView {
    public void showMessage(String msg) {
        System.out.println(msg);
    }

    public void showSystemMessage(String msg) {
        System.out.println("[System] " + msg);
    }
}
