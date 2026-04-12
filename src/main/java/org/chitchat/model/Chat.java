package org.chitchat.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
public class Chat {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @ToString.Exclude
    private String chatId;
    @Column(unique = true)
    private String chatKey;
    private LocalDateTime timeStamp;
    private int lastSequenceId;
    @OneToMany(mappedBy = "chat", cascade = CascadeType.ALL)
    @JsonManagedReference
    @ToString.Exclude
    private List<Message> messageList;

}
