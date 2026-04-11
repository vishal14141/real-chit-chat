package org.chitchat.service;

import org.chitchat.model.Chat;
import org.chitchat.model.Message;
import org.chitchat.model.MessagePayload;
import org.chitchat.repository.ChatRepository;
import org.chitchat.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class MessageService {

    @Autowired
    private ChatRepository chatRepository;

    @Autowired
    private MessageRepository messageRepository;


    public MessagePayload sendMessage(MessagePayload payload) {
        Message message = convertMessage(payload);
        message.setTimeStamp(LocalDateTime.now());

        String key = payload.getSenderId().compareTo(payload.getReceiverId()) < 0 ?
                payload.getSenderId() + "_" + payload.getReceiverId() :
                payload.getReceiverId() + "_" + payload.getSenderId();

        Chat chat = chatRepository.findByChatKey(key).orElseGet(() -> {
            Chat newChat = new Chat();
            newChat.setChatKey(key);
            newChat.setTimeStamp(LocalDateTime.now());
            return chatRepository.save(newChat);
        });

        message.setChat(chat);
        messageRepository.save(message);
        return payload;
    }


    private Message convertMessage(MessagePayload payload) {
        Message message = new Message();
        message.setTimeStamp(LocalDateTime.now());
        message.setContent(payload.getContent());
        message.setSenderId(payload.getSenderId());
        message.setReceiverId(payload.getReceiverId());
        return message;
    }
}
