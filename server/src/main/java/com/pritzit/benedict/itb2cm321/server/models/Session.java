package com.pritzit.benedict.itb2cm321.server.models;

import lombok.*;
import org.springframework.web.socket.WebSocketSession;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Session {
    private String name;
    private WebSocketSession session;
}
