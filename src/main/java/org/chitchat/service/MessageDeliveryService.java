package org.chitchat.service;

import lombok.extern.slf4j.Slf4j;
import org.chitchat.model.MessageAcknowledgement;
import org.chitchat.model.MessagePayload;
import org.chitchat.model.TypingPayload;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class MessageDeliveryService {


    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    public void deliverMessage(String receiverId, String destination, MessagePayload message) {
        log.info("Delivering message to receiver : {}, and destination : {} and content : {}", receiverId, destination, message.getContent());
        simpMessagingTemplate.convertAndSendToUser(receiverId, destination, message);
    }

    public void deliverAck(String receiverId, String destination, MessageAcknowledgement ack) {
        log.info("Delivering ack to receiver : {}, and destination : {} and ack status : {}", receiverId, destination, ack.getStatus());
        simpMessagingTemplate.convertAndSendToUser(receiverId, destination, ack);
    }

    public void sendTyping(String receiverId, String destination, TypingPayload typingPayload) {
        log.info("Delivering typing event to receiver : {}, and destination : {} and typing status : {}", receiverId, destination, typingPayload.isTyping());
        simpMessagingTemplate.convertAndSendToUser(receiverId, destination, typingPayload);
    }

}
