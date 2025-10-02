package com.pritzit.benedict.itb2cm321.client.components;

import com.pritzit.benedict.itb2cm321.client.config.WebsocketConfig;
import com.pritzit.benedict.itb2cm321.common.models.Message;
import com.pritzit.benedict.itb2cm321.common.services.MessageConstructorService;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketHttpHeaders;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

@Slf4j
@RequiredArgsConstructor
@Component
public class WebsocketConnector {
    private final WebsocketConfig config;
    private final CustomTextWebsocketHandler handler;
    private final MessageConstructorService messageConstructorService;
    private WebSocketSession currentSession;

    @PostConstruct
    public void connect() {
        log.info("Connecting to websocket with name {}: {}", config.getName(), config.getUrl());

        StandardWebSocketClient client = new StandardWebSocketClient();
        WebSocketHttpHeaders headers = new WebSocketHttpHeaders();

        try {
            URI uri = new URI(config.getUrl() + "?name=" + config.getName());
            client.execute(handler, headers, uri).thenAccept((session) -> {
                currentSession = session;
                sendMessage("Hallo Server!");
            });
        } catch (URISyntaxException e) {
            log.error("Error connecting to websocket: {}", e.getMessage());
        }
    }

    public void sendMessage(String message){
        if(currentSession == null || !currentSession.isOpen()){
            log.error("Websocket is not open");
            return;
        }

        String messageObject = messageConstructorService.generateMessageJson(config.getName(), null, message);
        try {
            currentSession.sendMessage(new TextMessage(messageObject));
        } catch (IOException e) {
            log.error("Could not send message to websocket: {}", e.getMessage());
        }
    }

    public boolean isConnected(){
        return currentSession != null && currentSession.isOpen();
    }
}
