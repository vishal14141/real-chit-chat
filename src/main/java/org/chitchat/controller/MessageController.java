package org.chitchat.controller;

import lombok.extern.slf4j.Slf4j;
import org.chitchat.config.WebSockerEventListener;
import org.chitchat.model.MessagePayload;
import org.chitchat.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Slf4j
@Controller
public class MessageController {

    @Autowired
    MessageService messageService;

    @Autowired
    SimpMessagingTemplate simpMessagingTemplate;

    @Autowired
    WebSockerEventListener webSockerEventListener;


    @MessageMapping("/sendMessage")
    public void sendMessage(@Payload MessagePayload message) {
        MessagePayload saved = messageService.sendMessage(message);
        if (webSockerEventListener.isUserOnline(message.getReceiverId())) {
            simpMessagingTemplate.convertAndSendToUser(message.getReceiverId(), "/queue/message", saved);
        } else {
            log.info("User is offline: {}", message.getReceiverId());
        }
    }
}
