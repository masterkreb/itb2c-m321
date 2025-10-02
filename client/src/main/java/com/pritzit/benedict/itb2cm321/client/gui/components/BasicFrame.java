package com.pritzit.benedict.itb2cm321.client.gui.components;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.swing.*;
import java.awt.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class BasicFrame {
    private final ChatPanel chatPanel;

    @PostConstruct
    public void init(){
        log.info("BasicFrame initialized");

        JFrame frame = new JFrame("ITB2CM321 Chat Client");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(600, 400);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());
        frame.add(chatPanel, BorderLayout.CENTER);
        frame.setVisible(true);
    }
}
