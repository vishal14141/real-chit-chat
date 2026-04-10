package org.chitchat.service;

import org.chitchat.model.Message;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class MessageService {

    private Map<String, List<Message>> map = new ConcurrentHashMap<>();

    public Message sendMessage(Message message){
        // can't trust server
        message.setTimeStamp(LocalDateTime.now());

        String key = message.getSenderId().compareTo(message.getReceiverId()) < 0 ?
                message.getSenderId() + "_" + message.getReceiverId() :
                message.getReceiverId() + "_" + message.getSenderId();

        map.computeIfAbsent(key, _ -> new ArrayList<>()).add(message);

        return message;
    }
}
