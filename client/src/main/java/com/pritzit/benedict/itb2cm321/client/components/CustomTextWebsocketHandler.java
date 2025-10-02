package com.pritzit.benedict.itb2cm321.client.components;

import com.pritzit.benedict.itb2cm321.client.gui.components.ChatPanel;
import com.pritzit.benedict.itb2cm321.common.models.Message;
import com.pritzit.benedict.itb2cm321.common.services.MessageConstructorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.util.List;
import java.util.function.Consumer;

@Slf4j
@RequiredArgsConstructor
@Component
public class CustomTextWebsocketHandler extends TextWebSocketHandler {
    private final MessageConstructorService messageConstructorService;

    private List<Consumer<Message>> messageConsumers;

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        log.info("Websocket connected: {}", session.getId());
        super.afterConnectionEstablished(session);
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        log.debug("Websocket message received: {}", message.getPayload());
        Message parsedMessage = messageConstructorService.deserializeMessage(message.getPayload(), session.getId());

        log.info("""
                        Message received:
                        Origin: {}
                        Destination: {}
                        Message Type: {}
                        Timestamp: {}
                        Message:
                        {}
                        """,
                parsedMessage.getHeader().getOrigin(),
                parsedMessage.getHeader().getDestination(),
                parsedMessage.getHeader().getType(),
                parsedMessage.getHeader().getTimestamp(),
                parsedMessage.getData().getMessage()
        );

        notifyMessageConsumers(parsedMessage);

        super.handleTextMessage(session, message);
    }

    private void notifyMessageConsumers(Message message) {
        messageConsumers.forEach(consumer -> consumer.accept(message));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        log.info("Websocket closed: {}", session.getId());
        super.afterConnectionClosed(session, status);
    }

    public void addMessageConsumer(Consumer<Message> consumer){
        if(messageConsumers == null){
            messageConsumers = List.of(consumer);
        } else {
            messageConsumers.add(consumer);
        }
    }
}
