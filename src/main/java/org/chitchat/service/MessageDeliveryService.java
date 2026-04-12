package org.chitchat.service;

import org.chitchat.model.Message;
import org.chitchat.model.MessageAcknowledgement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class MessageDeliveryService {


    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    public void deliverMessage(String receiverId, String destination, Message messageList) {
        simpMessagingTemplate.convertAndSendToUser(receiverId, destination, messageList);
    }

    public void deliverAck(String receiverId, String destination, MessageAcknowledgement ack) {
        simpMessagingTemplate.convertAndSendToUser(receiverId, destination, ack);
    }

}
