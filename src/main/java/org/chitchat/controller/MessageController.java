package org.chitchat.controller;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.chitchat.model.MessageAcknowledgement;
import org.chitchat.model.MessagePayload;
import org.chitchat.model.TypingPayload;
import org.chitchat.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.List;

@Slf4j
@Controller
public class MessageController {

    @Autowired
    private MessageService messageService;


    @MessageMapping("/sendMessage")
    public void sendMessage(@Valid @Payload MessagePayload message, Principal principal) {
        if (principal == null || principal.getName() == null) {
            log.error("Unauthorized message attempt");
            return;
        }

        String currentUser = principal.getName();
        log.info("Message received from {}", currentUser);

        message.setSenderId(currentUser);
        messageService.processMessage(message);
    }

    @MessageMapping("/ack")
    public void ack(@Valid @Payload List<MessageAcknowledgement> ackList, Principal principal) {
        if (principal == null || principal.getName() == null) {
            log.error("Unauthorized ACK attempt");
            return;
        }
        String currentUser = principal.getName();
        log.info("Received ack from user {}", principal.getName());
        messageService.updateStatus(ackList, currentUser);
    }

    @MessageMapping("/typing")
    public void typing(@Payload TypingPayload typingPayload, Principal principal) {
        if (principal == null || principal.getName() == null) {
            return;
        }
        log.info("Typing event received from user : {}", principal.getName());
        messageService.sendTyping(principal.getName(), typingPayload);
    }

}
