package org.chitchat.controller;

import org.chitchat.model.Message;
import org.chitchat.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class MessageController {

    @Autowired
    MessageService messageService;

    @Autowired
    SimpMessagingTemplate simpMessagingTemplate;


    @MessageMapping("/sendMessage")
    public void sendMessage(@Payload Message message) {
        Message saved = messageService.sendMessage(message);
        simpMessagingTemplate.convertAndSendToUser(message.getReceiverId() , "/queue/messages", saved);
    }
}
