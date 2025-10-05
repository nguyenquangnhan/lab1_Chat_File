import controller.ChatClient;

import java.util.Scanner;

public class MainClient {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        System.out.print("Nhập tên của bạn: ");
        String username = sc.nextLine();

        ChatClient client = new ChatClient(username);
        client.start();
    }
}
