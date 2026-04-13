package org.chitchat.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TypingPayload {

    private String senderId;
    private String receiverId;
    private boolean isTyping;
}
