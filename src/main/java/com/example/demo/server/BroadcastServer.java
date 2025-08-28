package com.example.demo.server;

import com.example.demo.config.WebSocketHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

@Component
public class BroadcastServer {

    private ServerSocket serverSocket;
    private List<ClientHandler> clients = new ArrayList<>();
    private boolean isRunning = false;
    private int port = 8080; // Puerto por defecto
    private final WebSocketHandler webSocketHandler;

    public BroadcastServer(WebSocketHandler webSocketHandler) {
        this.webSocketHandler = webSocketHandler;
    }

    public void start(int port) {
        if (isRunning) {
            System.out.println("El servidor ya está en ejecución.");
            return;
        }

        this.port = port;
        try {
            serverSocket = new ServerSocket(port);
            isRunning = true;
            System.out.println("Servidor iniciado en el puerto: " + port);

            // Hilo para aceptar conexiones de clientes
            new Thread(this::acceptClients).start();

        } catch (IOException e) {
            System.err.println("Error al iniciar el servidor: " + e.getMessage());
        }
    }

    private void acceptClients() {
        while (isRunning) {
            try {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Nuevo cliente conectado: " + clientSocket.getInetAddress());

                ClientHandler clientHandler = new ClientHandler(clientSocket, this);
                clients.add(clientHandler);
                new Thread(clientHandler).start();

            } catch (IOException e) {
                if (isRunning) {
                    System.err.println("Error al aceptar cliente: " + e.getMessage());
                }
            }
        }
    }

    public void broadcastMessage(String message, ClientHandler sender) {
        String formattedMessage = "[" + sender.getClientInfo() + "]: " + message;
        System.out.println("Transmitiendo mensaje: " + formattedMessage);
        for (ClientHandler client : clients) {
            if (client != sender) {
                client.sendMessage(formattedMessage);
            }
        }

        // Para clientes WebSocket (página HTML)
        webSocketHandler.broadcastMessage(formattedMessage);
    }

    public void removeClient(ClientHandler client) {
        clients.remove(client);
        System.out.println("Cliente desconectado. Clientes activos: " + clients.size());
    }

    public void stop() {
        isRunning = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            for (ClientHandler client : clients) {
                client.close();
            }
            clients.clear();
            System.out.println("Servidor detenido.");
        } catch (IOException e) {
            System.err.println("Error al detener el servidor: " + e.getMessage());
        }
    }

    public boolean isRunning() {
        return isRunning;
    }
}