package org.chitchat.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
public class Chat {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String chatId;
    @Column(unique = true)
    private String chatKey;
    private LocalDateTime timeStamp;
    @OneToMany(mappedBy = "chat", cascade = CascadeType.ALL)
    private List<Message> messageList;
}
