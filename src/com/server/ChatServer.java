package com.server;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;

public class ChatServer {
    public static Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();
    public static void main(String[] args){
        int port = 5000;
        System.out.println("Chat server started on port "+ port);

        try(ServerSocket serverSocket = new ServerSocket(port)){
            while(true){
                Socket socket = serverSocket.accept();
                System.out.println("New client connected");
                ClientHandler clientHandler = new ClientHandler(socket);
                new Thread(clientHandler).start();
            }
        }catch (Exception e){
            e.printStackTrace();
        }

    }
}
