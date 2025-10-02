package com.pritzit.benedict.itb2cm321.server.config;

import com.pritzit.benedict.itb2cm321.server.components.Websocket;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

@Configuration
@EnableWebSocket
@RequiredArgsConstructor
public class WebsocketConfig implements WebSocketConfigurer {
    private final Websocket websocket;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
//        registry.addHandler(new SynAckMiddleware(websocket), "/ws").setAllowedOrigins("*");
        registry.addHandler(websocket, "/ws").setAllowedOrigins("*");
    }
}
