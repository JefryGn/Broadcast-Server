package com.example.demo.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private Socket socket;
    private BroadcastServer server;
    private PrintWriter out;
    private BufferedReader in;
    private String clientInfo;

    public ClientHandler(Socket socket, BroadcastServer server) {
        this.socket = socket;
        this.server = server;
        this.clientInfo = socket.getInetAddress().getHostAddress() + ":" + socket.getPort();
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            System.out.println("Cliente conectado: " + clientInfo);

            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                System.out.println("Mensaje de " + clientInfo + ": " + inputLine);
                server.broadcastMessage(inputLine, this);
            }

        } catch (IOException e) {
            System.err.println("Error en ClientHandler para " + clientInfo + ": " + e.getMessage());
        } finally {
            close();
            server.removeClient(this);
        }
    }

    public void sendMessage(String message) {
        if (out != null) {
            out.println(message);
        }
    }

    public void close() {
        try {
            if (in != null) in.close();
            if (out != null) out.close();
            if (socket != null && !socket.isClosed()) socket.close();
            System.out.println("Cliente desconectado: " + clientInfo);
        } catch (IOException e) {
            System.err.println("Error al cerrar conexión de " + clientInfo + ": " + e.getMessage());
        }
    }

    public String getClientInfo() {
        return clientInfo;
    }
}
