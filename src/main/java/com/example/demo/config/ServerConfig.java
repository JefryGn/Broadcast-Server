package com.example.demo.config;

import com.example.demo.server.BroadcastServer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServerConfig {

    @Bean
    public BroadcastServer broadcastServer(WebSocketHandler webSocketHandler) {
        return new BroadcastServer(webSocketHandler);
    }
}
