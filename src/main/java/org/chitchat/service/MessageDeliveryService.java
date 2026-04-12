package org.chitchat.service;

import org.chitchat.model.MessageAcknowledgement;
import org.chitchat.model.MessagePayload;
import org.chitchat.model.TypingPayload;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class MessageDeliveryService {


    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    public void deliverMessage(String receiverId, String destination, MessagePayload message) {
        simpMessagingTemplate.convertAndSendToUser(receiverId, destination, message);
    }

    public void deliverAck(String receiverId, String destination, MessageAcknowledgement ack) {
        simpMessagingTemplate.convertAndSendToUser(receiverId, destination, ack);
    }

    public void sendTyping(String receiverId, String destination, TypingPayload typingPayload) {
        simpMessagingTemplate.convertAndSendToUser(receiverId, destination, typingPayload);
    }

}
