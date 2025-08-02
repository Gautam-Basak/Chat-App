package com.javaminds.chatapp.websocket.config;

import com.javaminds.chatapp.websocket.ChatEndpoint;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.server.standard.SpringConfigurator;
import jakarta.websocket.server.ServerEndpointConfig;

@Configuration
public class WebSocketConfig extends ServerEndpointConfig.Configurator {

    public ServerEndpointConfig chatEndpointConfig() {
        return ServerEndpointConfig.Builder
                .create(ChatEndpoint.class, "/chat")
                .configurator(new SpringConfigurator())
                .build();
    }
}

