package com.server;

import java.io.*;
import java.net.Socket;

public class ClientHandler implements Runnable{
    private Socket socket;
    private PrintWriter out;
    private String username;

    public ClientHandler(Socket socket){
        this.socket = socket;
    }
    @Override
    public void run(){
        try{
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
            while(true){
                out.println("Enter your username: ");
                username = in.readLine();

                if(username == null || username.trim().isEmpty()){
                    out.println("Username cannot be empty.");
                    continue;
                }
                if(isUsernameTaken(username)){
                    out.println("Username already taken. Try another.");
                    continue;
                }
                break;
            }

            while(username == null || username.trim().isEmpty()){
                out.println("Username cannot be empty. Enter again: ");
                username = in.readLine();
            }
            ChatServer.clients.add(this);
            broadcast("[JOIN] " + username + " joined the chat");
            String message;
            while((message = in.readLine())!=null){
                if(message.equalsIgnoreCase("/exit")){
                    break;
                }
                if(message.equalsIgnoreCase("/users")){
                    sendUserList();
                    continue;
                }
                if(message.startsWith("/dm")){
                    handleDirectMessage(message);
                    continue;
                }

                broadcast("[" + username + "]: "+message);
            }
        }catch(Exception e){
            System.out.println("Client disconnected");
        }finally {
            ChatServer.clients.remove(this);
            broadcast("[LEAVE] " + username + " left the chat");
            try{
                socket.close();
            }catch(IOException ignored){}
        }
    }
    private void broadcast (String message){
        for(ClientHandler client : ChatServer.clients){
            client.out.println(message);
        }
    }
    public String getUsername(){
        return username;
    }

    private void sendUserList(){
        out.println("Online users: ");
        for(ClientHandler client : ChatServer.clients){
            out.println("- " + client.getUsername());
        }
    }
    private boolean isUsernameTaken(String name){
        for(ClientHandler client : ChatServer.clients){
            if(client.getUsername().equalsIgnoreCase(name)){
                return true;
            }
        }
        return false;
    }
    private ClientHandler findClientByUsername(String name){
        for(ClientHandler client: ChatServer.clients){
            if(client.getUsername().equalsIgnoreCase(name)){
                return client;
            }
        }
        return null;
    }
    private void handleDirectMessage(String message){
        String[] parts = message.split(" ", 3);
        if(parts.length < 3){
            out.println("Usage: /dm <username> <message>");
            return;
        }

        String targetUsername = parts[1];
        String dmMessage = parts[2];

        ClientHandler target = findClientByUsername(targetUsername);
        if(target == null){
            out.println("User not found: " + targetUsername);
            return;
        }

        target.out.println("[DM from " + username + "]: " + dmMessage);
        out.println("[DM to " + targetUsername + "]: " + dmMessage);
    }
}