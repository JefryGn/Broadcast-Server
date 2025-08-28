package com.example.demo.command;

import com.example.demo.server.BroadcastServer;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;

@ShellComponent
public class ServerCommand {

    private final BroadcastServer broadcastServer;

    public ServerCommand(BroadcastServer broadcastServer) {
        this.broadcastServer = broadcastServer;
    }

    @ShellMethod(key = "broadcast-server start", value = "Iniciar servidor de transmisión")
    public String startServer(
            @ShellOption(defaultValue = "8080") int port) {

        if (broadcastServer.isRunning()) {
            return "El servidor ya está en ejecución.";
        }

        broadcastServer.start(port);
        return "Servidor iniciado en el puerto: " + port;
    }
}
