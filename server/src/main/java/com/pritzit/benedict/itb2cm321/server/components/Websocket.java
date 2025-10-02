package com.pritzit.benedict.itb2cm321.server.components;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pritzit.benedict.itb2cm321.common.models.MessageType;
import com.pritzit.benedict.itb2cm321.common.models.SessionInfo;
import com.pritzit.benedict.itb2cm321.common.services.MessageConstructorService;
import com.pritzit.benedict.itb2cm321.server.models.Session;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.util.Arrays;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@RequiredArgsConstructor
@Component
public class Websocket implements WebSocketHandler {

    private final ObjectMapper mapper;
    private final MessageConstructorService messageConstructorService;

    private static ConcurrentHashMap<String, Session> sessions = new ConcurrentHashMap<>();

    @PostConstruct
    public void printConfiguration() {
        log.info("Component: Websocket initialized");
    }

    @Scheduled(fixedDelay = 5, timeUnit = TimeUnit.SECONDS)
    public void printMessage() {
        String sessionInfo = getSessionInfoOutput();
        log.info(sessionInfo);

        SessionInfo info = generateSessionInfo();

        String json = messageConstructorService.serializeSessionInfo(info);

        sendServerMessageToClients(json);
    }

    private SessionInfo generateSessionInfo(){
        SessionInfo sessionInfo = SessionInfo.builder()
                .connectedClients(sessions.size())
                .build();

        log.debug("Generated session info: {}", sessionInfo);
        return sessionInfo;
    }

    /**
     * Generates and returns a formatted string containing information about active websocket sessions.
     *
     * The output includes the total number of active sessions and details of each session,
     * such as the session's name and ID.
     *
     * @return A formatted string summarizing the active websocket sessions managed by the application.
     */
    private String getSessionInfoOutput() {
        return String.format(
                """
                        +---------------------------+
                        | Websocket Session Manager |
                        +---------------------------+
                        Active Sessions: %1s
                        %2s
                        """
                , sessions.size(),
                sessions.values().stream()
                        .map(session -> "  - " + session.getName() + ": " + session.getSession().getId())
                        .collect(Collectors.joining("\n"))
        );
    }

    /**
     * This method is triggered after a WebSocket connection has been established. It processes the query parameters
     * from the WebSocket session's URI to extract the "name" parameter (if present) and logs the details of the connection.
     *
     * @param session the WebSocket session that has been established
     * @throws Exception if an error occurs during the processing of the connection initialization
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        String query = session.getUri().getQuery();
        String name = null;

        if (query != null) {
            log.debug("Query: {}", query);

            // Query parameter nach & auftrennen
            String[] params = query.split("&");

            // Array auf "name=" filtern
            name = Arrays.stream(params).filter(p -> p.startsWith("name=")).findFirst().orElse(null);
            if (name != null) {
                name = name.replace("name=", "");
                log.debug("Name: {}", name);
            }
        }

        log.info("Websocket connected with name: {} and id: {}", name, session.getId());
        addSession(
                Session.builder()
                        .name(name != null ? name : "anonymous")
                        .session(session)
                        .build()
        );
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) throws Exception {
        log.info("Websocket message received: {}", message.getPayload());

        try {
            broadcastMessage(message, session.getId());
        } catch (JsonProcessingException e) {
            log.error("Error processing message: {}", e.getMessage());
            log.error("", e);
        }
    }

    private void sendServerMessageToClients(String message) {
        String json = messageConstructorService.generateMessageJson("server", null, MessageType.ServerInfo, message);
        WebSocketMessage<String> payload = new TextMessage(json);

        for (Session session : sessions.values()) {
            try {
                session.getSession().sendMessage(payload);
            } catch (Exception e) {
                log.error("Error sending message to session: {}", session.getSession().getId());
                log.error("", e);
            }
        }
    }

    private void broadcastMessage(WebSocketMessage<?> message, String senderId) throws JsonProcessingException {
        String name = "anonymous";

        Optional<Session> sender = getSession(senderId);
        if (sender.isPresent())
            name = sender.get().getName();

        WebSocketMessage<String> payload = new TextMessage((String) message.getPayload());
        for (Session session : sessions.values()) {
            if (!session.getSession().getId().equals(senderId)) {
                try {
                    session.getSession().sendMessage(payload);
                } catch (Exception e) {
                    log.error("Error sending message to session: {}", session.getSession().getId());
                    log.error("", e);
                }
            }
        }
    }

    private WebSocketMessage<String> constructBroadcastMessage(String name, String payload) throws JsonProcessingException {
        String json = messageConstructorService.generateMessageJson(name, null, payload);
        return new TextMessage(json);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        log.error("Websocket transport error: {}", exception.getMessage());
        log.error("", exception);
    }

    /**
     * This method is called after a WebSocket connection has been closed.
     * It allows any necessary cleanup or processing related to the connection closure.
     *
     * @param session     the WebSocket session that has been closed
     * @param closeStatus the status object containing details on why the connection was closed
     * @throws Exception if an error occurs during the handling of the connection closure
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus closeStatus) throws Exception {
        log.info("Websocket closed: {}", session.getId());
        removeSession(session.getId());
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    private Optional<Session> getSession(String id) {
        return Optional.ofNullable(sessions.get(id));
    }

    private void addSession(Session session) {
        sessions.put(session.getSession().getId(), session);
    }

    private void removeSession(String id) {
        sessions.remove(id);
    }
}
