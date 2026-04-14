package org.chitchat.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class ChatParticipant {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String chatParticipantId;
    @ManyToOne
    @JoinColumn(name = "chat_id")
    private Chat chat;
    @JoinColumn(name = "user_id")
    @ManyToOne
    private User user;

    private int unreadCount;
}
