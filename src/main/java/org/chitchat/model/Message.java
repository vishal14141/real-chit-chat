package org.chitchat.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class Message {

    private String senderId;
    private String receiverId;
    private String content;
    private LocalDateTime timeStamp;
    private int sequenceId;
}