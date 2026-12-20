package chatgui;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Server {

    private static final int PORT = 6000;
    private static final List<ClientHandler> clients = new ArrayList<>();

    public static void main(String[] args) throws IOException {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Chat server started on port " + PORT);
            serve(serverSocket);
        }
    }

    static void serve(ServerSocket serverSocket) throws IOException {
        while (!serverSocket.isClosed()) {
            Socket socket = serverSocket.accept();
            ClientHandler handler = new ClientHandler(socket);
            new Thread(handler, "chat-client-handler").start();
        }
    }

    static synchronized boolean registerClient(ClientHandler newClient) {
        for (ClientHandler client : clients) {
            if (client.getUsername().equalsIgnoreCase(newClient.getUsername())) {
                return false;
            }
        }

        for (ClientHandler client : clients) {
            newClient.sendMessage("JOIN:" + client.getUsername());
        }

        clients.add(newClient);
        broadcast("JOIN:" + newClient.getUsername());
        return true;
    }

    static synchronized void broadcast(String message) {
        for (ClientHandler client : clients) {
            client.sendMessage(message);
        }
    }

    static synchronized void removeClient(ClientHandler client) {
        if (clients.remove(client)) {
            broadcast("LEAVE:" + client.getUsername());
        }
    }
}
