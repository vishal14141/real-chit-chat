package org.chitchat.model;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MessagePayload {

    @NotBlank
    private String senderId;
    @NotBlank
    private String receiverId;
    @NotBlank
    private String content;
    private LocalDateTime timeStamp;
    private int sequenceId;
}