package client;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ChatClient {

    public static void main(String[] args) {
        String host = "localhost";
        int port = 5000;

        try {
            Socket socket = new Socket(host, port);
            System.out.println("Connected to chat server");

            PrintWriter out =
                    new PrintWriter(socket.getOutputStream(), true);

            BufferedReader in =
                    new BufferedReader(new InputStreamReader(socket.getInputStream()));

            // Thread to receive messages
            new Thread(() -> {
                try {
                    String msg;
                    while ((msg = in.readLine()) != null) {
                        System.out.println(msg);
                    }
                } catch (Exception e) {
                    System.out.println("Disconnected from server");
                }
            }).start();

            // Main thread sends messages
            Scanner scanner = new Scanner(System.in);
            while (true) {
                String message = scanner.nextLine();
                out.println(message); // IMPORTANT
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
