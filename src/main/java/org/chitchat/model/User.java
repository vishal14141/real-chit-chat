package org.chitchat.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;

@Setter
@Getter
@Entity
public class User {

    @Id
    private String userId;
    private LocalDateTime createdAt;
    private LocalDateTime lastSeen;
    @OneToMany(mappedBy = "user")
    private Set<ChatParticipant> chats;
}
