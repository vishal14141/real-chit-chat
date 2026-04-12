package org.chitchat.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TypingPayload {

    private String senderId;
    private String receiverId;
    private boolean isTyping;
}
