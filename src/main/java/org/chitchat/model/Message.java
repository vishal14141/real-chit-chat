package org.chitchat.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;

@Data
@Entity
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @ToString.Exclude
    private String messageId;
    private String senderId;
    private String receiverId;
    private String content;
    private LocalDateTime createdAt;
    private int sequenceId;
    private MessageStatus status;
    @ManyToOne
    @JoinColumn(name = "chat_id")
    @JsonBackReference
    @ToString.Exclude
    private Chat chat;
}
