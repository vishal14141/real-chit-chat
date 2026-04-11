package org.chitchat.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String messageId;
    private String senderId;
    private String receiverId;
    private String content;
    private LocalDateTime timeStamp;
    private int sequenceId;
    @ManyToOne
    @JoinColumn(name = "chat_id")
    private Chat chat;
}
