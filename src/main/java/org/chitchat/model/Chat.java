package org.chitchat.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Getter
@Setter
@Entity
public class Chat {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String chatId;
    @Column(unique = true)
    private String chatKey;
    private LocalDateTime createdAt;
    private int lastSequenceId;

    @OneToMany(mappedBy = "chat", cascade = CascadeType.ALL)
    private Set<ChatParticipant> participants;
}
