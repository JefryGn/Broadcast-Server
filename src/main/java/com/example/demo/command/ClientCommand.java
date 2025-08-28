package com.example.demo.command;

import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

@ShellComponent
public class ClientCommand {

    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    private boolean isConnected = false;

    @ShellMethod(key = "broadcast-server connect", value = "Conectar al servidor de transmisión")
    public String connectToServer(
            @ShellOption(defaultValue = "localhost") String host,
            @ShellOption(defaultValue = "8080") int port) {

        if (isConnected) {
            return "Ya está conectado al servidor.";
        }

        try {
            socket = new Socket(host, port);
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            isConnected = true;

            // Hilo para recibir mensajes del servidor
            new Thread(this::receiveMessages).start();

            return "Conectado al servidor " + host + ":" + port + ". Escribe 'exit' para desconectar.";

        } catch (IOException e) {
            return "Error al conectar: " + e.getMessage();
        }
    }

    private void receiveMessages() {
        try {
            String message;
            while (isConnected && (message = in.readLine()) != null) {
                System.out.println("Mensaje recibido: " + message);
            }
        } catch (IOException e) {
            if (isConnected) {
                System.err.println("Error al recibir mensajes: " + e.getMessage());
            }
        } finally {
            disconnect();
        }
    }

    @ShellMethod(key = "send", value = "Enviar mensaje al servidor")
    public String sendMessage(String message) {
        if (!isConnected) {
            return "No está conectado a ningún servidor. Use 'broadcast-server connect' primero.";
        }

        if ("exit".equalsIgnoreCase(message)) {
            disconnect();
            return "Desconectado del servidor.";
        }

        out.println(message);
        return "Mensaje enviado: " + message;
    }

    @ShellMethod(key = "disconnect", value = "Desconectar del servidor")
    public String disconnect() {
        if (!isConnected) {
            return "No está conectado a ningún servidor.";
        }

        try {
            isConnected = false;
            if (out != null) out.close();
            if (in != null) in.close();
            if (socket != null && !socket.isClosed()) socket.close();
            return "Desconectado del servidor.";
        } catch (IOException e) {
            return "Error al desconectar: " + e.getMessage();
        }
    }

    public boolean isConnected() {
        return isConnected;
    }
}
